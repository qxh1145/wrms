package com.cfrms.api.jobs;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.core.health.JobRunStatus;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

/**
 * Shared execution harness for DB-scanning background jobs (Story 0.11 / AD-13 rule 6).
 * Enforces {@code pg_try_advisory_xact_lock}, batch limits from {@link SettingKey#JOB_BATCH_LIMIT},
 * bounded {@code job_run} auditing with retention pruning, and out-of-transaction external calls
 * via short {@link TransactionTemplate} boundaries without {@code REQUIRES_NEW} or {@code noRollbackFor}.
 */
@Component
public class ScanningJobExecutor {

	private static final Logger log = LoggerFactory.getLogger(ScanningJobExecutor.class);
	private static final int MAX_ERROR_CODE_LENGTH = 120;
	private static final int RETENTION_PRUNE_BATCH = 500;

	private final JdbcClient jdbcClient;
	private final JobRunRepository jobRunRepository;
	private final SettingsService settingsService;
	private final Clock clock;
	private final Duration historyRetention;
	private final TransactionTemplate writeTx;

	ScanningJobExecutor(
		JdbcClient jdbcClient,
		JobRunRepository jobRunRepository,
		SettingsService settingsService,
		Clock clock,
		PlatformTransactionManager transactionManager,
		@Value("${cfrms.jobs.history-retention:14d}") Duration historyRetention
	) {
		this.jdbcClient = jdbcClient;
		this.jobRunRepository = jobRunRepository;
		this.settingsService = settingsService;
		this.clock = clock;
		this.historyRetention = historyRetention;
		this.writeTx = new TransactionTemplate(transactionManager);
		this.writeTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		this.writeTx.setReadOnly(false);
	}

	/**
	 * Executes a DB-only scanning job inside one transaction guarded by {@code pg_try_advisory_xact_lock}.
	 * Passes {@link SettingKey#JOB_BATCH_LIMIT} to {@code workInTx}.
	 */
	public JobExecutionResult executeLocked(JobAdvisoryLock job, ToIntFunction<Integer> workInTx) {
		Objects.requireNonNull(job, "job");
		Objects.requireNonNull(workInTx, "workInTx");
		Instant startedAt = Instant.now(clock);
		try {
			JobExecutionResult result = writeTx.execute(status -> {
				if (!tryAcquireLock(job)) {
					return JobExecutionResult.skippedLocked();
				}
				int batchLimit = settingsService.getInt(SettingKey.JOB_BATCH_LIMIT);
				int processed = Math.max(0, workInTx.applyAsInt(batchLimit));
				saveJobRunAndPruneOld(job, startedAt, Instant.now(clock), JobRunStatus.SUCCEEDED, processed, null);
				return JobExecutionResult.succeeded(processed);
			});
			return result != null ? result : JobExecutionResult.skippedLocked();
		}
		catch (RuntimeException ex) {
			recordFailureSafely(job, startedAt, ex);
			throw ex;
		}
	}

	/**
	 * Executes a scanning job with an external service call following the strict three-step model:
	 * short claim TX under {@code pg_try_advisory_xact_lock}, external call strictly outside any TX,
	 * then short result-recording TX that also writes {@code job_run} (AD-13 rule 6, AD-25).
	 */
	public <C, R> JobExecutionResult executeThreeStep(
		JobAdvisoryLock job,
		Function<Integer, C> claimInTx,
		Function<C, R> externalStepOutsideTx,
		ToIntFunction<R> recordInTx
	) {
		Objects.requireNonNull(job, "job");
		Objects.requireNonNull(claimInTx, "claimInTx");
		Objects.requireNonNull(externalStepOutsideTx, "externalStepOutsideTx");
		Objects.requireNonNull(recordInTx, "recordInTx");

		Instant startedAt = Instant.now(clock);
		ClaimResult<C> claim;
		try {
			claim = writeTx.execute(status -> {
				if (!tryAcquireLock(job)) {
					return ClaimResult.skipped();
				}
				int batchLimit = settingsService.getInt(SettingKey.JOB_BATCH_LIMIT);
				C payload = claimInTx.apply(batchLimit);
				return ClaimResult.claimed(payload);
			});
		}
		catch (RuntimeException ex) {
			recordFailureSafely(job, startedAt, ex);
			throw ex;
		}

		if (claim == null || !claim.acquired()) {
			return JobExecutionResult.skippedLocked();
		}

		try {
			if (TransactionSynchronizationManager.isActualTransactionActive()) {
				throw new IllegalStateException("External job step must execute outside any database transaction");
			}
			R externalResult = externalStepOutsideTx.apply(claim.payload());
			Integer processed = writeTx.execute(status -> {
				int count = Math.max(0, recordInTx.applyAsInt(externalResult));
				saveJobRunAndPruneOld(job, startedAt, Instant.now(clock), JobRunStatus.SUCCEEDED, count, null);
				return count;
			});
			return JobExecutionResult.succeeded(processed != null ? processed : 0);
		}
		catch (RuntimeException ex) {
			recordFailureSafely(job, startedAt, ex);
			throw ex;
		}
	}

	private boolean tryAcquireLock(JobAdvisoryLock job) {
		Boolean acquired = jdbcClient.sql("SELECT pg_try_advisory_xact_lock(:lockId)")
			.param("lockId", job.lockId())
			.query(Boolean.class)
			.single();
		return Boolean.TRUE.equals(acquired);
	}

	private void saveJobRunAndPruneOld(
		JobAdvisoryLock job,
		Instant startedAt,
		Instant finishedAt,
		JobRunStatus status,
		int processedCount,
		String errorCode
	) {
		Instant effectiveFinished = finishedAt.isBefore(startedAt) ? startedAt : finishedAt;
		UUID savedId = UUID.randomUUID();
		JobRunEntity entity = new JobRunEntity(
			savedId,
			job,
			startedAt,
			effectiveFinished,
			status,
			processedCount,
			errorCode
		);
		jobRunRepository.save(entity);

		Instant retentionCutoff = effectiveFinished.minus(historyRetention);
		jdbcClient.sql("""
			DELETE FROM job_run
			WHERE id IN (
			    SELECT id
			    FROM job_run
			    WHERE job_name = :jobName
			      AND id <> :keepId
			      AND started_at < :cutoff
			    ORDER BY started_at ASC, id ASC
			    LIMIT :limit
			)
			""")
			.param("jobName", job.name())
			.param("keepId", savedId)
			.param("cutoff", OffsetDateTime.ofInstant(retentionCutoff, ZoneOffset.UTC))
			.param("limit", RETENTION_PRUNE_BATCH)
			.update();
	}

	private void recordFailureSafely(JobAdvisoryLock job, Instant startedAt, RuntimeException ex) {
		String errorCode = ex.getClass().getSimpleName();
		if (errorCode.length() > MAX_ERROR_CODE_LENGTH) {
			errorCode = errorCode.substring(0, MAX_ERROR_CODE_LENGTH);
		}
		log.warn("Background job {} failed errorCode={}", job.name(), errorCode);
		try {
			final String safeErrorCode = errorCode;
			writeTx.executeWithoutResult(status ->
				saveJobRunAndPruneOld(job, startedAt, Instant.now(clock), JobRunStatus.FAILED, 0, safeErrorCode)
			);
		}
		catch (RuntimeException recordEx) {
			ex.addSuppressed(recordEx);
		}
	}

	private record ClaimResult<C>(boolean acquired, C payload) {

		private static <C> ClaimResult<C> skipped() {
			return new ClaimResult<>(false, null);
		}

		private static <C> ClaimResult<C> claimed(C payload) {
			return new ClaimResult<>(true, payload);
		}
	}
}
