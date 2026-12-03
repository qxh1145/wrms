package com.cfrms.api.core.health;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Coarse health indicator value for the health endpoint.
 */
@Schema(name = "HealthStatus", description = "Coarse health indicator")
public enum HealthStatus {
	UP,
	DOWN
}
