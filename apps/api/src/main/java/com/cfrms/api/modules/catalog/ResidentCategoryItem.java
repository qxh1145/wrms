package com.cfrms.api.modules.catalog;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Active report category exposed to resident submission UI (Story 1.1).
 */
@Schema(name = "ResidentCategoryItem", description = "Active report category")
public record ResidentCategoryItem(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name) {
}
