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
 * Resident-facing catalog endpoint returning active domains, active categories, and the
 * pilot domain flag (Story 1.1).
 */
@RestController
@RequestMapping("/api/v1/resident/categories")
@Tag(name = "Resident Catalog")
public class ResidentCatalogController {

	private final CatalogSeedUseCase catalogSeedUseCase;

	public ResidentCatalogController(CatalogSeedUseCase catalogSeedUseCase) {
		this.catalogSeedUseCase = catalogSeedUseCase;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "List active domains and categories", description = "Returns active domains with their active categories and pilot flag.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Active catalog",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ResidentCategoriesResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not a resident",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResidentCategoriesResponse getCategories() {
		return catalogSeedUseCase.getResidentCategories();
	}
}
