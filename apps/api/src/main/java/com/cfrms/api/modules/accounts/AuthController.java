package com.cfrms.api.modules.accounts;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientIpResolver;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Authentication endpoints: username/password login (web cookie or mobile Bearer token)
 * and idempotent logout (Stories 1.3 and 1.6, AD-5, AD-14, AD-22).
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth")
public class AuthController {

	private final WebLoginUseCase webLoginUseCase;
	private final WebLogoutUseCase webLogoutUseCase;
	private final ZaloLoginUseCase zaloLoginUseCase;
	private final ClientIpResolver clientIpResolver;
	private final LoginRateLimiter loginRateLimiter;
	private final SessionService sessionService;

	public AuthController(
		WebLoginUseCase webLoginUseCase,
		WebLogoutUseCase webLogoutUseCase,
		ZaloLoginUseCase zaloLoginUseCase,
		ClientIpResolver clientIpResolver,
		LoginRateLimiter loginRateLimiter,
		SessionService sessionService
	) {
		this.webLoginUseCase = webLoginUseCase;
		this.webLogoutUseCase = webLogoutUseCase;
		this.zaloLoginUseCase = zaloLoginUseCase;
		this.clientIpResolver = clientIpResolver;
		this.loginRateLimiter = loginRateLimiter;
		this.sessionService = sessionService;
	}

	@PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "login",
		summary = "Staff login",
		description = "Authenticates staff accounts with username and password. "
			+ "Web (`X-Client: web` or omitted) issues a session cookie; "
			+ "mobile (`X-Client: mobile`) returns the opaque Bearer token in the body. "
			+ "Enforces IP rate limit and lockout."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Login succeeded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = LoginResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Invalid username or password",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Account locked or wrong platform",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Rate limit exceeded or login temporarily locked",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<LoginResponse> login(
		@Valid @RequestBody LoginRequest request,
		HttpServletRequest httpRequest
	) {
		String rateLimitKey = clientIpResolver.resolveRateLimitKey(httpRequest);
		loginRateLimiter.consumeOrThrow(rateLimitKey);

		ClientType requestedClient = resolveLoginClient(httpRequest);
		WebLoginUseCase.Outcome outcome = webLoginUseCase.authenticate(request, requestedClient);
		return switch (outcome) {
			case WebLoginUseCase.Outcome.Authenticated authenticated -> {
				LoginResponse body = new LoginResponse(
					requestedClient.usesBearerToken() ? authenticated.session().rawToken() : null,
					authenticated.me()
				);
				if (requestedClient.usesCookie()) {
					yield ResponseEntity.ok()
						.header(
							HttpHeaders.SET_COOKIE,
							sessionService.buildWebSessionCookie(authenticated.session().rawToken()).toString()
						)
						.body(body);
				}
				yield ResponseEntity.ok(body);
			}
			case WebLoginUseCase.Outcome.InvalidCredentials ignored -> throw new BusinessException(
				ApiErrorCode.UNAUTHENTICATED,
				ApiErrorMessages.INVALID_CREDENTIALS
			);
			case WebLoginUseCase.Outcome.LoginLocked ignored -> throw new BusinessException(
				ApiErrorCode.LOGIN_LOCKED,
				ApiErrorMessages.LOGIN_LOCKED
			);
			case WebLoginUseCase.Outcome.AccountLocked ignored -> throw new BusinessException(
				ApiErrorCode.ACCOUNT_LOCKED,
				ApiErrorMessages.ACCOUNT_LOCKED
			);
			case WebLoginUseCase.Outcome.WrongPlatform wrongPlatform -> throw new BusinessException(
				ApiErrorCode.WRONG_PLATFORM,
				wrongPlatform.expectedClient().wrongPlatformMessage()
			);
		};
	}

	@PostMapping(value = "/zalo", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "loginWithZalo",
		summary = "Zalo Mini App login",
		description = "Verifies a Zalo Mini App user access token against Zalo Graph /v2.0/me, provisions the RESIDENT account if absent, and issues a server-side Bearer session."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Zalo authentication succeeded and Mini App session issued",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ZaloLoginResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed or disallowed client identity field",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Invalid or expired Zalo access token",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Account locked or wrong platform",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Rate limit exceeded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "503", description = "Zalo Graph API unavailable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ZaloLoginResponse loginWithZalo(
		@Valid @RequestBody ZaloLoginRequest request,
		HttpServletRequest httpRequest
	) {
		String rateLimitKey = "zalo:" + clientIpResolver.resolveRateLimitKey(httpRequest);
		loginRateLimiter.consumeOrThrow(rateLimitKey);

		ZaloLoginUseCase.Outcome outcome = zaloLoginUseCase.authenticate(request);
		return switch (outcome) {
			case ZaloLoginUseCase.Outcome.Authenticated authenticated -> authenticated.response();
			case ZaloLoginUseCase.Outcome.InvalidToken ignored -> throw new BusinessException(
				ApiErrorCode.UNAUTHENTICATED,
				ApiErrorMessages.UNAUTHENTICATED
			);
			case ZaloLoginUseCase.Outcome.Unavailable ignored -> throw new BusinessException(
				ApiErrorCode.ZALO_UNAVAILABLE,
				ApiErrorMessages.ZALO_UNAVAILABLE
			);
			case ZaloLoginUseCase.Outcome.AccountLocked ignored -> throw new BusinessException(
				ApiErrorCode.ACCOUNT_LOCKED,
				ApiErrorMessages.ACCOUNT_LOCKED
			);
			case ZaloLoginUseCase.Outcome.WrongPlatform wrongPlatform -> throw new BusinessException(
				ApiErrorCode.WRONG_PLATFORM,
				wrongPlatform.expectedClient().wrongPlatformMessage()
			);
		};
	}

	@PostMapping("/logout")
	@Operation(
		operationId = "logout",
		summary = "Logout",
		description = "Idempotent logout: revokes the active server-side session if present, "
			+ "optionally deletes this device's FCM token when still owned by the actor, "
			+ "and always clears the web session cookie."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Logged out"),
		@ApiResponse(responseCode = "403", description = "Missing X-Client header or forbidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> logout(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@Valid @RequestBody(required = false) LogoutRequest request,
		HttpServletResponse httpResponse
	) {
		httpResponse.addHeader(
			HttpHeaders.SET_COOKIE,
			sessionService.buildClearedWebSessionCookie().toString()
		);
		if (actor != null) {
			String deviceToken = request != null ? request.deviceToken() : null;
			webLogoutUseCase.logout(actor, deviceToken);
		}
		return ResponseEntity.noContent().build();
	}

	private static ClientType resolveLoginClient(HttpServletRequest request) {
		String headerValue = request.getHeader(SessionAuthenticationFilter.CLIENT_HEADER);
		if (headerValue == null || headerValue.isBlank()) {
			return ClientType.WEB;
		}
		ClientType client = ClientType.fromWireValue(headerValue)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN));
		// Password login is only for staff web/mobile clients (not Mini App Zalo).
		if (client != ClientType.WEB && client != ClientType.MOBILE) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		return client;
	}
}
