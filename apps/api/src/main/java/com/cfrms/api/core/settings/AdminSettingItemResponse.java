package com.cfrms.api.core.settings;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminSettingItemResponse", description = "System setting entry for admin configuration management")
public record AdminSettingItemResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String key,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) SettingValueType valueType,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String value,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant updatedAt) {
}
