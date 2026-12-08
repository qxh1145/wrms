package com.cfrms.api.core.health;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Public health payload.
 */
@Schema(name = "HealthResponse", description = "Operational health payload")
public record HealthResponse(
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) HealthStatus status,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) HealthStatus db,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) HealthStatus ai,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Latest execution record per background job") List<JobHealthSummary> jobs) {
}
