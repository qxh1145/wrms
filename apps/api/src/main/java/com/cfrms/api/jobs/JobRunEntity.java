package com.cfrms.api.jobs;

import java.time.Instant;
import java.util.UUID;

import com.cfrms.api.core.health.JobRunStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Private JPA entity for {@code job_run}. Owned solely by {@code jobs} (AD-13 rule 6,
 * AD-27 rule 1).
 */
@Entity
@Table(name = "job_run")
class JobRunEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "job_name", nullable = false, updatable = false)
	private JobAdvisoryLock jobName;

	@Column(name = "started_at", nullable = false, updatable = false)
	private Instant startedAt;

	@Column(name = "finished_at", nullable = false, updatable = false)
	private Instant finishedAt;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, updatable = false)
	private JobRunStatus status;

	@Column(name = "processed_count", nullable = false, updatable = false)
	private int processedCount;

	@Column(name = "error_code", updatable = false)
	private String errorCode;

	protected JobRunEntity() {
	}

	JobRunEntity(
		UUID id,
		JobAdvisoryLock jobName,
		Instant startedAt,
		Instant finishedAt,
		JobRunStatus status,
		int processedCount,
		String errorCode
	) {
		this.id = id;
		this.jobName = jobName;
		this.startedAt = startedAt;
		this.finishedAt = finishedAt;
		this.status = status;
		this.processedCount = processedCount;
		this.errorCode = errorCode;
	}

	UUID getId() {
		return id;
	}

	JobAdvisoryLock getJobName() {
		return jobName;
	}

	Instant getStartedAt() {
		return startedAt;
	}

	Instant getFinishedAt() {
		return finishedAt;
	}

	JobRunStatus getStatus() {
		return status;
	}

	int getProcessedCount() {
		return processedCount;
	}

	String getErrorCode() {
		return errorCode;
	}
}
