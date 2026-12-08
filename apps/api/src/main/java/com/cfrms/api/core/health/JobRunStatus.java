package com.cfrms.api.core.health;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Execution outcome of a background job run exposed in {@code GET /api/v1/health} (AD-13 rule 6).
 */
@Schema(name = "JobRunStatus", description = "Execution outcome of a background job run")
public enum JobRunStatus {
	SUCCEEDED,
	FAILED
}
