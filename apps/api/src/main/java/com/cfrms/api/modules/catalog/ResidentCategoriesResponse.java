package com.cfrms.api.modules.catalog;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload for {@code GET /api/v1/resident/categories} (Story 1.1).
 */
@Schema(name = "ResidentCategoriesResponse", description = "Active domains and categories for resident submission")
public record ResidentCategoriesResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<ResidentDomainItem> domains) {
}
