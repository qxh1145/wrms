package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminCreateUnitRequest", description = "Fields for creating a processing unit")
public record AdminCreateUnitRequest(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Unique unit code") String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {
			"SPECIALIZED_DEPARTMENT", "PUBLIC_SERVICE_UNIT", "EXTERNAL_AGENCY"
		}) String unitType,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = { "IN_SYSTEM", "EXTERNAL" }) String mode) {
}
