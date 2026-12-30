package com.cfrms.api.jobs;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * One-shot maintenance runner invoked by {@code deploy/restore.sh} before opening the API
 * (AD-15 rule 8). Drains all expired purge/cleanup batches deterministically and fails fast
 * if any batch fails or cannot acquire its PostgreSQL advisory lock.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@ConditionalOnProperty(name = "cfrms.maintenance.run-purge-and-exit", havingValue = "true")
public class PurgeMaintenanceRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(PurgeMaintenanceRunner.class);
	private static final int MAX_DRAIN_ROUNDS = 10_000;

	private final ExpiredImagePurgeUseCase expiredImagePurgeUseCase;
	private final UnattachedImageCleanupUseCase unattachedImageCleanupUseCase;
	private final SessionCleanupUseCase sessionCleanupUseCase;
	private final IdempotencyCleanupUseCase idempotencyCleanupUseCase;

	public PurgeMaintenanceRunner(
		ExpiredImagePurgeUseCase expiredImagePurgeUseCase,
		UnattachedImageCleanupUseCase unattachedImageCleanupUseCase,
		SessionCleanupUseCase sessionCleanupUseCase,
		IdempotencyCleanupUseCase idempotencyCleanupUseCase
	) {
		this.expiredImagePurgeUseCase = expiredImagePurgeUseCase;
		this.unattachedImageCleanupUseCase = unattachedImageCleanupUseCase;
		this.sessionCleanupUseCase = sessionCleanupUseCase;
		this.idempotencyCleanupUseCase = idempotencyCleanupUseCase;
	}

	@Override
	public void run(ApplicationArguments args) {
		int expiredImages = drain("expired_images", expiredImagePurgeUseCase::purgeExpiredImagesWithResult);
		int unattachedImages = drain("unattached_images", unattachedImageCleanupUseCase::cleanExpiredUploadsWithResult);
		int sessions = drain("expired_sessions", sessionCleanupUseCase::purgeExpiredSessionsWithResult);
		int idempotencyKeys = drain("expired_idempotency_keys", idempotencyCleanupUseCase::purgeExpiredKeysWithResult);
		log.info(
			"restore_purge_completed expiredImages={} unattachedImages={} sessions={} idempotencyKeys={}",
			expiredImages,
			unattachedImages,
			sessions,
			idempotencyKeys
		);
	}

	private static int drain(String taskName, Supplier<JobExecutionResult> batchRunner) {
		int total = 0;
		for (int round = 0; round < MAX_DRAIN_ROUNDS; round++) {
			JobExecutionResult result = batchRunner.get();
			if (!result.acquired()) {
				throw new IllegalStateException(
					"Purge task '" + taskName + "' failed to acquire PostgreSQL advisory lock; aborting restore purge."
				);
			}
			int processed = result.processedCount();
			total += processed;
			if (processed <= 0) {
				return total;
			}
		}
		throw new IllegalStateException("Purge task '" + taskName + "' exceeded max drain rounds (" + MAX_DRAIN_ROUNDS + ")");
	}
}
