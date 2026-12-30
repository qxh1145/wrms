package com.cfrms.api.modules.catalog;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminDomainItem", description = "Domain, including hidden ones, with all of its categories")
public record AdminDomainItem(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Domain is the configured pilot domain") boolean pilot,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Instant hiddenAt,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminCategoryItem> categories) {

	public AdminDomainItem {
		categories = List.copyOf(Objects.requireNonNull(categories, "categories"));
	}
}
