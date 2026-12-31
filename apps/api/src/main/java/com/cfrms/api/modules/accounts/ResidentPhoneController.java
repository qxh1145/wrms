package com.cfrms.api.modules.accounts;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.LoginRateLimiter;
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

/**
 * Resident first-time phone registration (Story 1.9). Guarded by {@code /api/v1/resident/**}.
 */
@RestController
@RequestMapping("/api/v1/resident/phone")
@Tag(name = "Resident Phone")
public class ResidentPhoneController {

	private final ResidentPhoneUseCase residentPhoneUseCase;
	private final LoginRateLimiter loginRateLimiter;

	public ResidentPhoneController(
		ResidentPhoneUseCase residentPhoneUseCase,
		LoginRateLimiter loginRateLimiter
	) {
		this.residentPhoneUseCase = residentPhoneUseCase;
		this.loginRateLimiter = loginRateLimiter;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "registerResidentPhone",
		summary = "Register resident phone",
		description = "Completes first-time resident registration with a Zalo phone token. "
			+ "Does not overwrite an existing registration."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Registration completed or already registered",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ResidentPhoneResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed or phone token invalid",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not a resident",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Rate limit exceeded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "503", description = "Zalo Graph API unavailable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResidentPhoneResponse registerResidentPhone(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestBody ResidentPhoneRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		loginRateLimiter.consumeOrThrow("resident-phone:" + actor.userId());
		return residentPhoneUseCase.register(actor, request);
	}
}
