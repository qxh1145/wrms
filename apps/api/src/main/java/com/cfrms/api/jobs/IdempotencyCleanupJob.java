package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for purging expired {@code idempotency_key} rows (AD-13, AD-19).
 * Delegates into {@link IdempotencyCleanupUseCase} without placing {@code @Transactional}
 * on the {@code @Scheduled} method (AD-27 rule 4).
 */
@Component
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class IdempotencyCleanupJob {

	private final IdempotencyCleanupUseCase idempotencyCleanupUseCase;

	public IdempotencyCleanupJob(IdempotencyCleanupUseCase idempotencyCleanupUseCase) {
		this.idempotencyCleanupUseCase = idempotencyCleanupUseCase;
	}

	@Scheduled(
		fixedDelayString = "${cfrms.idempotency.cleanup-interval:1h}",
		initialDelayString = "${cfrms.jobs.initial-delay:10s}"
	)
	public void run() {
		idempotencyCleanupUseCase.purgeExpiredKeys();
	}
}
