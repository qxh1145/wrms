package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for purging expired server-side sessions (AD-13). Delegates into
 * {@link SessionCleanupUseCase} without holding a transaction on the scheduled method.
 */
@Component
@ConditionalOnProperty(name = "cfrms.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class SessionCleanupJob {

	private final SessionCleanupUseCase sessionCleanupUseCase;

	public SessionCleanupJob(SessionCleanupUseCase sessionCleanupUseCase) {
		this.sessionCleanupUseCase = sessionCleanupUseCase;
	}

	@Scheduled(
		fixedDelayString = "${cfrms.auth.cleanup-interval:15m}",
		initialDelayString = "${cfrms.jobs.initial-delay:10s}"
	)
	public void run() {
		sessionCleanupUseCase.purgeExpiredSessions();
	}
}
