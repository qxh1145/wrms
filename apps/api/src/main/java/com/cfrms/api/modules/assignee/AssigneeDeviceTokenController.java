package com.cfrms.api.modules.assignee;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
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
 * Assignee device-token registration (Story 1.6, AD-10). Secured by {@code /assignee/**}
 * → {@code TASK_ASSIGNEE}.
 */
@RestController
@RequestMapping("/api/v1/assignee")
@Tag(name = "Assignee")
public class AssigneeDeviceTokenController {

	private final RegisterDeviceTokenUseCase registerDeviceTokenUseCase;

	public AssigneeDeviceTokenController(RegisterDeviceTokenUseCase registerDeviceTokenUseCase) {
		this.registerDeviceTokenUseCase = registerDeviceTokenUseCase;
	}

	@PostMapping(value = "/device-token", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "registerDeviceToken",
		summary = "Register FCM device token",
		description = "Registers the device FCM token for the authenticated TASK_ASSIGNEE. "
			+ "If the token already exists for another account, it is reassigned to this account."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Device token registered"),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not TASK_ASSIGNEE",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> registerDeviceToken(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@Valid @RequestBody DeviceTokenRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		registerDeviceTokenUseCase.register(actor, request.token());
		return ResponseEntity.noContent().build();
	}
}
