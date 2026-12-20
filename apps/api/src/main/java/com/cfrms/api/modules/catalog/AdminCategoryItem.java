package com.cfrms.api.modules.catalog;

import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminCategoryItem", description = "Category with its own hidden state")
public record AdminCategoryItem(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true, description = "Set only when the category itself is hidden") Instant hiddenAt) {
}
