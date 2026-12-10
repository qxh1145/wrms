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
import com.cfrms.api.core.auth.LoginRateLimiter;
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
import jakarta.validation.Valid;

/**
 * Web authentication endpoints: login with IP rate limiting and session cookie issuance, and
 * authenticated logout (Story 1.3, AD-5, AD-14, AD-22).
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth")
public class AuthController {

	private final WebLoginUseCase webLoginUseCase;
	private final WebLogoutUseCase webLogoutUseCase;
	private final ClientIpResolver clientIpResolver;
	private final LoginRateLimiter loginRateLimiter;
	private final SessionService sessionService;

	public AuthController(
		WebLoginUseCase webLoginUseCase,
		WebLogoutUseCase webLogoutUseCase,
		ClientIpResolver clientIpResolver,
		LoginRateLimiter loginRateLimiter,
		SessionService sessionService
	) {
		this.webLoginUseCase = webLoginUseCase;
		this.webLogoutUseCase = webLogoutUseCase;
		this.clientIpResolver = clientIpResolver;
		this.loginRateLimiter = loginRateLimiter;
		this.sessionService = sessionService;
	}

	@PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "login",
		summary = "Web login",
		description = "Authenticates web staff accounts with username and password, enforcing IP rate limit and lockout."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Login succeeded and session cookie issued",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = MeResponse.class))),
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
	public ResponseEntity<MeResponse> login(
		@Valid @RequestBody LoginRequest request,
		HttpServletRequest httpRequest
	) {
		String clientIp = clientIpResolver.resolve(httpRequest);
		loginRateLimiter.consumeOrThrow(clientIp);

		WebLoginUseCase.Outcome outcome = webLoginUseCase.authenticate(request);
		return switch (outcome) {
			case WebLoginUseCase.Outcome.Authenticated authenticated -> ResponseEntity.ok()
				.header(
					HttpHeaders.SET_COOKIE,
					sessionService.buildWebSessionCookie(authenticated.session().rawToken()).toString()
				)
				.body(authenticated.me());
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

	@PostMapping("/logout")
	@Operation(
		operationId = "logout",
		summary = "Web logout",
		description = "Deletes the active server-side session and clears the session cookie."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Logged out"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Missing X-Client header or forbidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> logout(@AuthenticationPrincipal AuthenticatedActor actor) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		webLogoutUseCase.logout(actor);
		return ResponseEntity.noContent()
			.header(HttpHeaders.SET_COOKIE, sessionService.buildClearedWebSessionCookie().toString())
			.build();
	}
}
