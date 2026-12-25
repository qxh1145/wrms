package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminCreateDomainRequest", description = "Fields for creating a domain")
public record AdminCreateDomainRequest(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Unique domain code, immutable after creation") String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name) {
}
