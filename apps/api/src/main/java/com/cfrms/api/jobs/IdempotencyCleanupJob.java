package com.cfrms.api.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for purging expired {@code idempotency_key} rows (AD-13, AD-19).
 * Delegates into {@link IdempotencyCleanupUseCase} without placing {@code @Transactional}
 * on the {@code @Scheduled} method (AD-27 rule 4).
 */
@Component
public class IdempotencyCleanupJob {

	private final IdempotencyCleanupUseCase idempotencyCleanupUseCase;

	public IdempotencyCleanupJob(IdempotencyCleanupUseCase idempotencyCleanupUseCase) {
		this.idempotencyCleanupUseCase = idempotencyCleanupUseCase;
	}

	@Scheduled(fixedDelayString = "${cfrms.idempotency.cleanup-interval:1h}")
	public void run() {
		idempotencyCleanupUseCase.purgeExpiredKeys();
	}
}
