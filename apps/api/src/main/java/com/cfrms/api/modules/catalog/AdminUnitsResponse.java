package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload for {@code GET /api/v1/admin/units} (Story 1.4).
 */
@Schema(name = "AdminUnitsResponse", description = "Active in-system processing units for admin assignment")
public record AdminUnitsResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminUnitOptionResponse> items) {

	public AdminUnitsResponse {
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
