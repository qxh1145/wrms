package com.cfrms.api.modules.catalog;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUpdateCategoryRequest", description = "Mutable fields for a category")
public record AdminUpdateCategoryRequest(
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "A category cannot move to another domain") UUID domainId,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true) String name) {
}
