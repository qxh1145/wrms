package com.cfrms.api.jobs;

import com.cfrms.api.core.health.JobRunStatus;

/**
 * Result of executing a scheduled background job attempt under PostgreSQL advisory locking.
 */
public record JobExecutionResult(
	boolean acquired,
	int processedCount,
	JobRunStatus status
) {

	public static JobExecutionResult skippedLocked() {
		return new JobExecutionResult(false, 0, null);
	}

	public static JobExecutionResult succeeded(int processedCount) {
		return new JobExecutionResult(true, processedCount, JobRunStatus.SUCCEEDED);
	}

	public static JobExecutionResult failed() {
		return new JobExecutionResult(true, 0, JobRunStatus.FAILED);
	}
}
