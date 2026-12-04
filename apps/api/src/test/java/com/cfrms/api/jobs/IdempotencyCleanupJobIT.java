package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class IdempotencyCleanupJobIT {

	@Autowired
	private IdempotencyCleanupUseCase idempotencyCleanupUseCase;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@AfterEach
	void clean() {
		jdbcClient.sql("DELETE FROM idempotency_key").update();
	}

	@Test
	void purgesKeysOlderThanConfiguredTtlWhileKeepingFreshKeys() {
		UUID accountId = UUID.randomUUID();
		Instant cutoff = Instant.now().minus(7, ChronoUnit.DAYS);

		UUID expiredId = insertKey(accountId, "expired-key", cutoff.minus(5, ChronoUnit.MINUTES));
		UUID freshId = insertKey(accountId, "fresh-key", cutoff.plus(5, ChronoUnit.MINUTES));

		int deleted = idempotencyCleanupUseCase.purgeExpiredKeys();
		assertThat(deleted).isEqualTo(1);

		List<UUID> remaining = jdbcClient.sql("SELECT id FROM idempotency_key")
			.query(UUID.class)
			.list();
		assertThat(remaining).containsExactly(freshId);
		assertThat(remaining).doesNotContain(expiredId);
	}

	@Test
	void skipsCleanupWhenAdvisoryLockIsHeldElsewhere() throws Exception {
		UUID accountId = UUID.randomUUID();
		Instant expiredAt = Instant.now().minus(8, ChronoUnit.DAYS);
		UUID expiredId = insertKey(accountId, "locked-expired-key", expiredAt);

		CountDownLatch lockAcquired = new CountDownLatch(1);
		CountDownLatch releaseLock = new CountDownLatch(1);
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
			Future<Void> holder = executor.submit(() -> {
				tx.executeWithoutResult(status -> {
					jdbcClient.sql("SELECT pg_advisory_xact_lock(:lockId)")
						.param("lockId", JobAdvisoryLock.IDEMPOTENCY_CLEANUP.lockId())
						.query(Object.class)
						.single();
					lockAcquired.countDown();
					try {
						if (!releaseLock.await(5, TimeUnit.SECONDS)) {
							throw new IllegalStateException("Timed out waiting to release advisory lock");
						}
					}
					catch (InterruptedException ex) {
						Thread.currentThread().interrupt();
						throw new IllegalStateException("Interrupted holding advisory lock", ex);
					}
				});
				return null;
			});

			assertThat(lockAcquired.await(5, TimeUnit.SECONDS)).isTrue();

			int deletedWhileLocked = idempotencyCleanupUseCase.purgeExpiredKeys();
			assertThat(deletedWhileLocked).isZero();
			assertThat(jdbcClient.sql("SELECT id FROM idempotency_key").query(UUID.class).list())
				.containsExactly(expiredId);

			releaseLock.countDown();
			holder.get(5, TimeUnit.SECONDS);
		}

		int deletedAfterRelease = idempotencyCleanupUseCase.purgeExpiredKeys();
		assertThat(deletedAfterRelease).isEqualTo(1);
	}

	private UUID insertKey(UUID accountId, String key, Instant createdAt) {
		UUID id = UUID.randomUUID();
		jdbcClient.sql("""
			INSERT INTO idempotency_key (id, account_id, command_name, idempotency_key, request_hash, resource_id, created_at)
			VALUES (:id, :accountId, 'JOB_TTL_CMD', :key, 'hash', :resId, :createdAt)
			""")
			.param("id", id)
			.param("accountId", accountId)
			.param("key", key)
			.param("resId", UUID.randomUUID())
			.param("createdAt", OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC))
			.update();
		return id;
	}
}
