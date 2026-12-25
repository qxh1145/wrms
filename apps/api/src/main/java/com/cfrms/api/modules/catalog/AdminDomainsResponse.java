package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminDomainsResponse", description = "All domains with their categories for admin management")
public record AdminDomainsResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminDomainItem> items) {

	public AdminDomainsResponse {
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
