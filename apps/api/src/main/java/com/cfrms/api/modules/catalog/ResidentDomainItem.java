package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Active domain with its active categories and pilot marker (Story 1.1).
 */
@Schema(name = "ResidentDomainItem", description = "Active domain with its active categories")
public record ResidentDomainItem(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean pilot,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<ResidentCategoryItem> categories) {
}
