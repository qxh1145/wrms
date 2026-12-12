package com.cfrms.api.modules.catalog;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Classification of processing units (Story 1.1 / PRD FR-5).
 */
@Schema(name = "UnitType", description = "Classification of processing units")
public enum UnitType {
	SPECIALIZED_DEPARTMENT,
	PUBLIC_SERVICE_UNIT,
	EXTERNAL_AGENCY
}
