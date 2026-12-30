package com.cfrms.api.jobs;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.SessionService;

/**
 * Purges expired server-side sessions under a non-blocking PostgreSQL advisory lock
 * via {@link ScanningJobExecutor} (AD-5, AD-13 rule 6).
 */
@Service
public class SessionCleanupUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final SessionService sessionService;

	public SessionCleanupUseCase(ScanningJobExecutor jobExecutor, SessionService sessionService) {
		this.jobExecutor = jobExecutor;
		this.sessionService = sessionService;
	}

	public int purgeExpiredSessions() {
		return purgeExpiredSessionsWithResult().processedCount();
	}

	public JobExecutionResult purgeExpiredSessionsWithResult() {
		return jobExecutor.executeLocked(
			JobAdvisoryLock.SESSION_CLEANUP,
			sessionService::purgeExpiredSessions
		);
	}
}
