package com.cfrms.api.core.auth;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Test helper for creating/locking synthetic users and issuing/expiring/deleting sessions
 * without exposing {@code UserEntity} or {@code SessionEntity} outside their owning packages.
 */
@TestComponent
public class AuthProbeSupport {

	private final JdbcTemplate jdbcTemplate;
	private final TransactionTemplate transactionTemplate;
	private final SessionService sessionService;

	public AuthProbeSupport(JdbcTemplate jdbcTemplate, PlatformTransactionManager transactionManager,
			SessionService sessionService) {
		this.jdbcTemplate = jdbcTemplate;
		this.transactionTemplate = new TransactionTemplate(transactionManager);
		this.sessionService = sessionService;
	}

	public UUID insertUser(Role role) {
		return insertUser(role, null);
	}

	public UUID insertUser(Role role, String zaloId) {
		UUID id = UUID.randomUUID();
		jdbcTemplate.update(
			"INSERT INTO \"user\" (id, role, locked_at, zalo_id) VALUES (?, ?, NULL, ?)",
			id, role.name(), zaloId
		);
		return id;
	}

	public CreatedSession createSession(UUID userId, Role role) {
		return createSession(userId, role, role.expectedClientType());
	}

	public CreatedSession createSession(UUID userId, Role role, ClientType clientType) {
		return transactionTemplate.execute(status -> sessionService.createSession(userId, role, clientType));
	}

	public void lockUser(UUID userId, Instant lockedAt) {
		jdbcTemplate.update("UPDATE \"user\" SET locked_at = ? WHERE id = ?", OffsetDateTime.from(lockedAt.atOffset(java.time.ZoneOffset.UTC)), userId);
	}

	public void deleteSession(UUID sessionId) {
		jdbcTemplate.update("DELETE FROM session WHERE id = ?", sessionId);
	}

	public void setSessionExpiresAt(UUID sessionId, Instant expiresAt) {
		jdbcTemplate.update("UPDATE session SET expires_at = ? WHERE id = ?",
			OffsetDateTime.from(expiresAt.atOffset(java.time.ZoneOffset.UTC)), sessionId);
	}

	public void setSessionMaxExpiresAt(UUID sessionId, Instant maxExpiresAt) {
		jdbcTemplate.update("UPDATE session SET max_expires_at = ? WHERE id = ?",
			OffsetDateTime.from(maxExpiresAt.atOffset(java.time.ZoneOffset.UTC)), sessionId);
	}

	public Instant getSessionExpiresAt(UUID sessionId) {
		OffsetDateTime value = jdbcTemplate.queryForObject(
			"SELECT expires_at FROM session WHERE id = ?", OffsetDateTime.class, sessionId);
		return value != null ? value.toInstant() : null;
	}

	public boolean sessionExists(UUID sessionId) {
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM session WHERE id = ?", Integer.class, sessionId);
		return count != null && count > 0;
	}

	public void setSessionLastActiveAt(UUID sessionId, Instant lastActiveAt) {
		jdbcTemplate.update("UPDATE session SET last_active_at = ? WHERE id = ?",
			OffsetDateTime.from(lastActiveAt.atOffset(java.time.ZoneOffset.UTC)), sessionId);
	}

	public Instant getSessionLastActiveAt(UUID sessionId) {
		OffsetDateTime value = jdbcTemplate.queryForObject(
			"SELECT last_active_at FROM session WHERE id = ?", OffsetDateTime.class, sessionId);
		return value != null ? value.toInstant() : null;
	}

	public String getSessionTokenHash(UUID sessionId) {
		return jdbcTemplate.queryForObject("SELECT token_hash FROM session WHERE id = ?", String.class, sessionId);
	}

	public void cleanAuthTables() {
		jdbcTemplate.update("DELETE FROM session");
		jdbcTemplate.update("DELETE FROM credential");
		jdbcTemplate.update("DELETE FROM \"user\"");
	}
}
