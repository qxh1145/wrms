package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUnitMemberResponse", description = "Staff account assigned to a processing unit")
public record AdminUnitMemberResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String fullName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String username,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean locked) {
}
