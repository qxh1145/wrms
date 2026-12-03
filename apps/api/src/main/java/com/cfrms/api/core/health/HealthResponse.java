package com.cfrms.api.core.health;

/**
 * Public health payload.
 */
public record HealthResponse(HealthStatus status, HealthStatus db, HealthStatus ai) {
}
