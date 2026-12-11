package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dispatch mode for processing units (Story 1.1 / AD-8 rule 3).
 */
@Schema(name = "UnitMode", description = "Dispatch mode for processing units")
public enum UnitMode {
	IN_SYSTEM,
	EXTERNAL
}
