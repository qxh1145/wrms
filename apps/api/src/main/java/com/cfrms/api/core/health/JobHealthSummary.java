package com.cfrms.api.core.health;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Latest recorded execution summary for a single scheduled background job (Story 0.11 / AD-13 rule 6).
 */
@Schema(name = "JobHealthSummary", description = "Latest execution record of a background job")
public record JobHealthSummary(
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String jobName,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) JobRunStatus status,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant startedAt,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant finishedAt,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED) int processedCount
) {
}
