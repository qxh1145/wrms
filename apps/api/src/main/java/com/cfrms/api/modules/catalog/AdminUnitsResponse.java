package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Available in-system units for account assignment.
 */
@Schema(name = "AdminUnitsResponse", description = "Visible in-system processing units for admin account assignment")
public record AdminUnitsResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminUnitOptionResponse> items) {

	public AdminUnitsResponse {
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
