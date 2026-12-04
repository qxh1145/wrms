package com.cfrms.api.jobs;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.SessionService;

/**
 * Purges expired server-side sessions under a non-blocking PostgreSQL advisory lock
 * (AD-5, AD-13 rule 6).
 */
@Service
public class SessionCleanupUseCase {

	private final JdbcClient jdbcClient;
	private final SessionService sessionService;

	public SessionCleanupUseCase(JdbcClient jdbcClient, SessionService sessionService) {
		this.jdbcClient = jdbcClient;
		this.sessionService = sessionService;
	}

	@Transactional
	public int purgeExpiredSessions() {
		Boolean acquired = jdbcClient.sql("SELECT pg_try_advisory_xact_lock(:lockId)")
			.param("lockId", JobAdvisoryLock.SESSION_CLEANUP.lockId())
			.query(Boolean.class)
			.single();
		if (!Boolean.TRUE.equals(acquired)) {
			return 0;
		}
		return sessionService.purgeExpiredSessions();
	}
}
