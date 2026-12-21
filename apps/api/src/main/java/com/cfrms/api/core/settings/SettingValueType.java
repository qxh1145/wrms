package com.cfrms.api.core.settings;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Typed storage format for {@code setting.value_type}.
 */
@Schema(name = "SettingValueType", description = "Typed storage format for system settings")
public enum SettingValueType {
	STRING,
	INTEGER,
	BOOLEAN,
	JSON
}
