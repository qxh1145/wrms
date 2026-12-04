package com.cfrms.api.jobs;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.idempotency.IdempotencyService;

/**
 * Purges expired {@code idempotency_key} records under a non-blocking PostgreSQL
 * transaction advisory lock (AD-13 rule 6, AD-19).
 */
@Service
public class IdempotencyCleanupUseCase {

	private final JdbcClient jdbcClient;
	private final IdempotencyService idempotencyService;

	public IdempotencyCleanupUseCase(JdbcClient jdbcClient, IdempotencyService idempotencyService) {
		this.jdbcClient = jdbcClient;
		this.idempotencyService = idempotencyService;
	}

	@Transactional
	public int purgeExpiredKeys() {
		Boolean acquired = jdbcClient.sql("SELECT pg_try_advisory_xact_lock(:lockId)")
			.param("lockId", JobAdvisoryLock.IDEMPOTENCY_CLEANUP.lockId())
			.query(Boolean.class)
			.single();
		if (!Boolean.TRUE.equals(acquired)) {
			return 0;
		}
		return idempotencyService.purgeExpiredKeys();
	}
}
