package com.cfrms.api.modules.accounts;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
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
import jakarta.validation.Valid;

/**
 * Current-account profile and password management endpoints (Story 1.3).
 */
@RestController
@RequestMapping("/api/v1/me")
@Tag(name = "Me")
public class MeController {

	private final MeQueryUseCase meQueryUseCase;
	private final ChangePasswordUseCase changePasswordUseCase;
	private final SessionService sessionService;

	public MeController(
		MeQueryUseCase meQueryUseCase,
		ChangePasswordUseCase changePasswordUseCase,
		SessionService sessionService
	) {
		this.meQueryUseCase = meQueryUseCase;
		this.changePasswordUseCase = changePasswordUseCase;
		this.sessionService = sessionService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "getMe",
		summary = "Get current account",
		description = "Returns identity, role, and forced password-change flag for the active session."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Authenticated account profile",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = MeResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public MeResponse getMe(@AuthenticationPrincipal AuthenticatedActor actor) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return meQueryUseCase.getMe(actor);
	}

	@PostMapping(value = "/password", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "changePassword",
		summary = "Change password",
		description = "Validates current password (counting wrong current passwords against the lockout counter), updates Argon2id hash, clears must_change_password, revokes other sessions, and rotates the current web session cookie."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Password updated and web session cookie rotated"),
		@ApiResponse(responseCode = "400", description = "Current password invalid or new password fails rules",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Login temporarily locked after repeated wrong passwords",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> changePassword(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@Valid @RequestBody ChangePasswordRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		ChangePasswordUseCase.Outcome outcome = changePasswordUseCase.changePassword(actor, request);
		return switch (outcome) {
			case ChangePasswordUseCase.Outcome.Changed changed -> {
				if (changed.newRawToken() != null) {
					yield ResponseEntity.noContent()
						.header(
							HttpHeaders.SET_COOKIE,
							sessionService.buildWebSessionCookie(changed.newRawToken()).toString()
						)
						.build();
				}
				yield ResponseEntity.noContent().build();
			}
			case ChangePasswordUseCase.Outcome.Rejected rejected -> throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				rejected.fields()
			);
			case ChangePasswordUseCase.Outcome.Locked ignored -> throw new BusinessException(
				ApiErrorCode.LOGIN_LOCKED,
				ApiErrorMessages.LOGIN_LOCKED
			);
		};
	}
}
