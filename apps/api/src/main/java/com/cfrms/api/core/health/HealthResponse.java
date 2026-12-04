package com.cfrms.api.core.health;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Public health payload. Overall {@code status} mirrors database readiness in Phase 3
 * because AI Module and background-job probes are not implemented yet.
 */
@Schema(name = "HealthResponse", description = "Operational health payload")
public record HealthResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) HealthStatus status,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) HealthStatus db) {
}
