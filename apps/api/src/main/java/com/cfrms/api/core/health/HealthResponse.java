package com.cfrms.api.core.health;

/**
 * Public health payload. Overall {@code status} mirrors database readiness in Phase 3
 * because AI Module and background-job probes are not implemented yet.
 */
public record HealthResponse(HealthStatus status, HealthStatus db) {
}
