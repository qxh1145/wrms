package com.cfrms.api.jobs;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.idempotency.IdempotencyService;

/**
 * Purges expired {@code idempotency_key} records under a non-blocking PostgreSQL
 * transaction advisory lock via {@link ScanningJobExecutor} (AD-13 rule 6, AD-19).
 */
@Service
public class IdempotencyCleanupUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final IdempotencyService idempotencyService;

	public IdempotencyCleanupUseCase(ScanningJobExecutor jobExecutor, IdempotencyService idempotencyService) {
		this.jobExecutor = jobExecutor;
		this.idempotencyService = idempotencyService;
	}

	public int purgeExpiredKeys() {
		return purgeExpiredKeysWithResult().processedCount();
	}

	public JobExecutionResult purgeExpiredKeysWithResult() {
		return jobExecutor.executeLocked(
			JobAdvisoryLock.IDEMPOTENCY_CLEANUP,
			idempotencyService::purgeExpiredKeys
		);
	}
}
