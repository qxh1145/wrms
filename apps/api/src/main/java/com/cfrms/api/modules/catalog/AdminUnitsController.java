package com.cfrms.api.modules.catalog;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Admin read-only processing-unit endpoints for staff account assignment (Story 1.4).
 */
@RestController
@RequestMapping("/api/v1/admin/units")
@Tag(name = "Admin Units")
public class AdminUnitsController {

	private final AdminUnitsQueryUseCase adminUnitsQueryUseCase;

	public AdminUnitsController(AdminUnitsQueryUseCase adminUnitsQueryUseCase) {
		this.adminUnitsQueryUseCase = adminUnitsQueryUseCase;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminUnits",
		summary = "List active in-system units",
		description = "Returns visible IN_SYSTEM processing units ordered by name for TASK_ASSIGNEE assignment."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Active in-system processing units",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUnitsResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUnitsResponse listUnits() {
		return adminUnitsQueryUseCase.listActiveInSystemUnits();
	}
}
