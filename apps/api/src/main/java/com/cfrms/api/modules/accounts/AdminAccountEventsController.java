package com.cfrms.api.modules.accounts;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.openapi.OpenApiConfiguration;
import com.cfrms.api.core.pagination.PageResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Admin endpoint for reading {@code ACCOUNT}-scoped history events (Story 1.5, AD-4).
 */
@RestController
@RequestMapping("/api/v1/admin/account-events")
@Tag(name = "Admin Account Events")
public class AdminAccountEventsController {

	private final AccountEventsQueryUseCase queryUseCase;

	public AdminAccountEventsController(AccountEventsQueryUseCase queryUseCase) {
		this.queryUseCase = queryUseCase;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminAccountEvents",
		summary = "List account history events (admin)",
		description = "Returns a paginated list of ACCOUNT-scoped history events, newest first."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Paginated account history events"),
		@ApiResponse(responseCode = "400", description = "Invalid pagination parameters",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public PageResult<AdminAccountEventResponse> listAccountEvents(
		@Parameter(description = "1-based page number", schema = @Schema(type = "integer", format = "int32", minimum = "1", defaultValue = "1"))
		@RequestParam(defaultValue = "1") int page,
		@Parameter(description = "Items per page (1-100)", schema = @Schema(type = "integer", format = "int32", minimum = "1", maximum = "100", defaultValue = "20"))
		@RequestParam(defaultValue = "20") int pageSize
	) {
		return queryUseCase.listAdminAccountEvents(page, pageSize);
	}
}
