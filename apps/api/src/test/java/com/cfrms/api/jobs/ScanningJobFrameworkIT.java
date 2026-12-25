package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.health.JobHealthSummary;
import com.cfrms.api.core.health.JobRunHealthProbe;
import com.cfrms.api.core.health.JobRunStatus;
import com.cfrms.api.core.settings.SettingKey;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ScanningJobFrameworkIT {

	@Autowired
	private ScanningJobExecutor scanningJobExecutor;

	@Autowired
	private JobRunHealthProbe jobRunHealthProbe;

	@Autowired
	private JdbcClient jdbcClient;

	@BeforeEach
	@AfterEach
	void cleanAndRestoreSettings() {
		jdbcClient.sql("DELETE FROM job_run").update();
		jdbcClient.sql("UPDATE setting SET value = '50' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();
	}

	@Test
	void concurrentRunnersAllowOnlyOneWinnerViaAdvisoryLockAndWriteOneJobRun() throws Exception {
		CountDownLatch firstEntered = new CountDownLatch(1);
		CountDownLatch releaseFirst = new CountDownLatch(1);
		AtomicInteger workExecutions = new AtomicInteger();

		try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
			Future<JobExecutionResult> first = pool.submit(() ->
				scanningJobExecutor.executeLocked(JobAdvisoryLock.SESSION_CLEANUP, batchLimit -> {
					workExecutions.incrementAndGet();
					firstEntered.countDown();
					try {
						if (!releaseFirst.await(5, TimeUnit.SECONDS)) {
							throw new IllegalStateException("Timed out waiting to release first job");
						}
					}
					catch (InterruptedException ex) {
						Thread.currentThread().interrupt();
						throw new IllegalStateException("Interrupted while running locked job", ex);
					}
					return 3;
				})
			);

			assertThat(firstEntered.await(5, TimeUnit.SECONDS)).isTrue();

			Future<JobExecutionResult> second = pool.submit(() ->
				scanningJobExecutor.executeLocked(JobAdvisoryLock.SESSION_CLEANUP, batchLimit -> {
					workExecutions.incrementAndGet();
					return 99;
				})
			);

			JobExecutionResult contenderResult = second.get(5, TimeUnit.SECONDS);
			assertThat(contenderResult.acquired()).isFalse();
			assertThat(contenderResult.processedCount()).isZero();
			assertThat(contenderResult.status()).isNull();

			releaseFirst.countDown();
			JobExecutionResult winnerResult = first.get(5, TimeUnit.SECONDS);
			assertThat(winnerResult.acquired()).isTrue();
			assertThat(winnerResult.processedCount()).isEqualTo(3);
			assertThat(winnerResult.status()).isEqualTo(JobRunStatus.SUCCEEDED);
		}

		assertThat(workExecutions.get()).isEqualTo(1);

		List<Map<String, Object>> runs = jdbcClient.sql(
			"SELECT job_name, status, processed_count, error_code FROM job_run"
		).query().listOfRows();
		assertThat(runs).hasSize(1);
		assertThat(runs.getFirst().get("job_name")).isEqualTo("SESSION_CLEANUP");
		assertThat(runs.getFirst().get("status")).isEqualTo("SUCCEEDED");
		assertThat(runs.getFirst().get("processed_count")).isEqualTo(3);
		assertThat(runs.getFirst().get("error_code")).isNull();
	}

	@Test
	void threeStepExecutionPassesSettingBatchLimitAndRunsExternalStepOutsideTransaction() {
		jdbcClient.sql("UPDATE setting SET value = '7' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();

		AtomicBoolean txActiveInClaim = new AtomicBoolean(false);
		AtomicBoolean txActiveInExternal = new AtomicBoolean(true);
		AtomicBoolean txActiveInRecord = new AtomicBoolean(false);
		AtomicInteger seenBatchLimit = new AtomicInteger(-1);

		JobExecutionResult result = scanningJobExecutor.executeThreeStep(
			JobAdvisoryLock.NOTIFICATION_PUSH,
			batchLimit -> {
				seenBatchLimit.set(batchLimit);
				txActiveInClaim.set(TransactionSynchronizationManager.isActualTransactionActive());
				return List.of("item-1", "item-2");
			},
			claimed -> {
				txActiveInExternal.set(TransactionSynchronizationManager.isActualTransactionActive());
				return claimed.size();
			},
			count -> {
				txActiveInRecord.set(TransactionSynchronizationManager.isActualTransactionActive());
				return count;
			}
		);

		assertThat(seenBatchLimit.get()).isEqualTo(7);
		assertThat(txActiveInClaim.get()).isTrue();
		assertThat(txActiveInExternal.get()).isFalse();
		assertThat(txActiveInRecord.get()).isTrue();
		assertThat(result.acquired()).isTrue();
		assertThat(result.processedCount()).isEqualTo(2);
		assertThat(result.status()).isEqualTo(JobRunStatus.SUCCEEDED);
	}

	@Test
	void failedExecutionPersistsFailedJobRunAndRethrows() {
		assertThatThrownBy(() -> scanningJobExecutor.executeLocked(JobAdvisoryLock.IDEMPOTENCY_CLEANUP, limit -> {
			throw new IllegalStateException("simulated failure");
		})).isInstanceOf(IllegalStateException.class);

		Map<String, Object> row = jdbcClient.sql(
			"SELECT job_name, status, processed_count, error_code FROM job_run"
		).query().singleRow();
		assertThat(row.get("job_name")).isEqualTo("IDEMPOTENCY_CLEANUP");
		assertThat(row.get("status")).isEqualTo("FAILED");
		assertThat(row.get("processed_count")).isEqualTo(0);
		assertThat(row.get("error_code")).isEqualTo("IllegalStateException");
	}

	@ParameterizedTest
	@EnumSource(JobAdvisoryLock.class)
	void everyJobAdvisoryLockCanRecordItsJobRun(JobAdvisoryLock job) {
		scanningJobExecutor.executeLocked(job, limit -> 1);

		List<String> recordedJobNames = jdbcClient.sql("SELECT job_name FROM job_run")
			.query(String.class)
			.list();
		assertThat(recordedJobNames).containsExactly(job.name());
	}

	@Test
	void prunesExpiredJobRunHistoryWhileRetainingLatestRunAndQueriesViaLateralProbe() {
		Instant oldStart = Instant.now().minus(15, ChronoUnit.DAYS);
		Instant oldFinish = oldStart.plusSeconds(2);
		jdbcClient.sql("""
			INSERT INTO job_run (id, job_name, started_at, finished_at, status, processed_count, error_code)
			VALUES (:id, 'UNATTACHED_IMAGE_CLEANUP', :startedAt, :finishedAt, 'SUCCEEDED', 4, NULL)
			""")
			.param("id", UUID.randomUUID())
			.param("startedAt", OffsetDateTime.ofInstant(oldStart, ZoneOffset.UTC))
			.param("finishedAt", OffsetDateTime.ofInstant(oldFinish, ZoneOffset.UTC))
			.update();

		scanningJobExecutor.executeLocked(JobAdvisoryLock.UNATTACHED_IMAGE_CLEANUP, limit -> 1);

		Integer rowCount = jdbcClient.sql(
			"SELECT COUNT(*) FROM job_run WHERE job_name = 'UNATTACHED_IMAGE_CLEANUP'"
		).query(Integer.class).single();
		assertThat(rowCount).isEqualTo(1);

		List<JobHealthSummary> summaries = jobRunHealthProbe.latestJobRuns();
		assertThat(summaries)
			.extracting(JobHealthSummary::jobName)
			.containsExactly("UNATTACHED_IMAGE_CLEANUP");
		assertThat(summaries.getFirst().status()).isEqualTo(JobRunStatus.SUCCEEDED);
		assertThat(summaries.getFirst().startedAt()).isAfter(oldStart);
	}
}
