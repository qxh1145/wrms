package com.cfrms.api.core.settings;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminSettingsResponse", description = "All non-secret system settings for admin management")
public record AdminSettingsResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AdminSettingItemResponse> items) {

	public AdminSettingsResponse {
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
