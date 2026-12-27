package com.cfrms.api.modules.accounts;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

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
 * Current-account profile, avatar, and password management endpoints (Story 1.3, Story 1.7).
 */
@RestController
@RequestMapping("/api/v1/me")
@Tag(name = "Me")
public class MeController {

	private final MeQueryUseCase meQueryUseCase;
	private final UpdateMeUseCase updateMeUseCase;
	private final UpdateMyAvatarUseCase updateMyAvatarUseCase;
	private final ChangePasswordUseCase changePasswordUseCase;
	private final SessionService sessionService;

	public MeController(
		MeQueryUseCase meQueryUseCase,
		UpdateMeUseCase updateMeUseCase,
		UpdateMyAvatarUseCase updateMyAvatarUseCase,
		ChangePasswordUseCase changePasswordUseCase,
		SessionService sessionService
	) {
		this.meQueryUseCase = meQueryUseCase;
		this.updateMeUseCase = updateMeUseCase;
		this.updateMyAvatarUseCase = updateMyAvatarUseCase;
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

	@PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "updateMe",
		summary = "Update current account profile",
		description = "Updates editable profile fields for the active session. Staff may update fullName, dateOfBirth, yearOfBirth, phone, and email; RESIDENT may only update fullName."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Updated account profile",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = MeResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed or disallowed fields sent",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Forbidden or password change required",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public MeResponse updateMe(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestBody UpdateMeRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return updateMeUseCase.updateMe(actor, request);
	}

	@PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "uploadMyAvatar",
		summary = "Upload current account avatar",
		description = "Validates, strips metadata, stores, and attaches an avatar image for staff roles."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Avatar updated",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = MeResponse.class))),
		@ApiResponse(responseCode = "400", description = "Invalid image file",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Forbidden role (RESIDENT) or password change required",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "413", description = "Image exceeds maximum upload size",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "415", description = "Unsupported image media type",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Rate limit or daily quota exceeded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public MeResponse uploadAvatar(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestPart("file") MultipartFile file
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return updateMyAvatarUseCase.uploadAvatar(actor, file);
	}

	@DeleteMapping(value = "/avatar", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "deleteMyAvatar",
		summary = "Remove current account avatar",
		description = "Detaches the current avatar for staff roles so the unattached image can expire and be cleaned up."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Avatar removed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = MeResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Forbidden role (RESIDENT) or password change required",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public MeResponse deleteAvatar(@AuthenticationPrincipal AuthenticatedActor actor) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return updateMyAvatarUseCase.deleteAvatar(actor);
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
