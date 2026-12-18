package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUnitsManagementResponse", description = "All processing units for admin management")
public record AdminUnitsManagementResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminUnitManagementItem> items) {

	public AdminUnitsManagementResponse {
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
