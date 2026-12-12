package com.cfrms.api.modules.catalog;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Active in-system unit option returned for staff account assignment (Story 1.4).
 */
@Schema(name = "AdminUnitOptionResponse", description = "Active in-system processing unit option")
public record AdminUnitOptionResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) UnitType unitType,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) UnitMode mode) {
}
