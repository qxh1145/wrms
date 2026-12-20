package com.cfrms.api.modules.catalog;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUnitDetailsResponse", description = "Processing unit and its assigned staff accounts")
public record AdminUnitDetailsResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) UnitType unitType,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) UnitMode mode,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Instant hiddenAt,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminUnitMemberResponse> assignees) {

	public AdminUnitDetailsResponse {
		assignees = List.copyOf(Objects.requireNonNull(assignees, "assignees"));
	}
}
