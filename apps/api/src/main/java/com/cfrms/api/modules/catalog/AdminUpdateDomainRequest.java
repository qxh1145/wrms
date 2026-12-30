package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUpdateDomainRequest", description = "Mutable fields for a domain")
public record AdminUpdateDomainRequest(
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Domain code is immutable") String code,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) String name) {
}
