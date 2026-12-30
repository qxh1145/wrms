package com.cfrms.api.core.settings;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AdminUpdateSettingRequest", description = "Request payload to update a system setting value")
public record AdminUpdateSettingRequest(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String value) {
}
