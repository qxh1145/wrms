package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUpdateUnitRequest", description = "Mutable fields for a processing unit")
public record AdminUpdateUnitRequest(
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Unit code is immutable") String code,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) String name,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, allowableValues = {
			"SPECIALIZED_DEPARTMENT", "PUBLIC_SERVICE_UNIT", "EXTERNAL_AGENCY"
		}) String unitType,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, allowableValues = {
			"IN_SYSTEM", "EXTERNAL"
		}) String mode) {
}
