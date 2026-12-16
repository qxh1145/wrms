package com.cfrms.api.modules.catalog;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Admin processing-unit management and account-assignment options.
 */
@RestController
@RequestMapping("/api/v1/admin/units")
@Tag(name = "Admin Units")
public class AdminUnitsController {

	private final AdminUnitsQueryUseCase adminUnitsQueryUseCase;
	private final AdminUnitsCommandUseCase adminUnitsCommandUseCase;

	public AdminUnitsController(
		AdminUnitsQueryUseCase adminUnitsQueryUseCase,
		AdminUnitsCommandUseCase adminUnitsCommandUseCase
	) {
		this.adminUnitsQueryUseCase = adminUnitsQueryUseCase;
		this.adminUnitsCommandUseCase = adminUnitsCommandUseCase;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminUnits",
		summary = "List processing units",
		description = "Returns all processing units, including hidden units, with account counts."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "All processing units",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUnitsManagementResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUnitsManagementResponse listUnits() {
		return adminUnitsQueryUseCase.listAllUnits();
	}

	@GetMapping(value = "/assignment-options", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminUnitAssignmentOptions",
		summary = "List assignable processing units",
		description = "Returns visible IN_SYSTEM units for TASK_ASSIGNEE account creation and editing."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Assignable processing units",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUnitsResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUnitsResponse listAssignmentOptions() {
		return adminUnitsQueryUseCase.listActiveInSystemUnits();
	}

	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "getAdminUnit", summary = "Get processing unit and assigned staff")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Processing unit details",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUnitDetailsResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Processing unit not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUnitDetailsResponse getUnit(@PathVariable UUID id) {
		return adminUnitsQueryUseCase.getUnit(id);
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "createAdminUnit", summary = "Create processing unit")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Processing unit created"),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Unit code already exists",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> createUnit(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestBody AdminCreateUnitRequest request
	) {
		UUID id = adminUnitsCommandUseCase.createUnit(actor, request);
		return ResponseEntity.created(URI.create("/api/v1/admin/units/" + id)).build();
	}

	@PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "updateAdminUnit", summary = "Update processing unit")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Processing unit updated"),
		@ApiResponse(responseCode = "400", description = "Validation failed or code is immutable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Processing unit not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Unit still has active assignees",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> updateUnit(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id,
		@RequestBody AdminUpdateUnitRequest request
	) {
		adminUnitsCommandUseCase.updateUnit(actor, id, request);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/hide")
	@Operation(operationId = "hideAdminUnit", summary = "Hide processing unit")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Processing unit hidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Processing unit not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Unit is already hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> hideUnit(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminUnitsCommandUseCase.hideUnit(actor, id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/unhide")
	@Operation(operationId = "unhideAdminUnit", summary = "Unhide processing unit")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Processing unit unhidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Processing unit not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Unit is not hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> unhideUnit(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminUnitsCommandUseCase.unhideUnit(actor, id);
		return ResponseEntity.noContent().build();
	}
}
