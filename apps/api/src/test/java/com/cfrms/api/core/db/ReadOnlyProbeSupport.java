package com.cfrms.api.core.db;

import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test-profile helpers for read-only transaction integration tests.
 */
@Service
@org.springframework.context.annotation.Profile("test")
public class ReadOnlyProbeSupport {

	private final JdbcTemplate jdbcTemplate;
	private final AtomicReference<String> lastSqlState = new AtomicReference<>();

	public ReadOnlyProbeSupport(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void clearCapturedSqlState() {
		lastSqlState.set(null);
	}

	public void captureSqlState(Throwable throwable) {
		lastSqlState.set(extractSqlState(throwable));
	}

	public String lastCapturedSqlState() {
		return lastSqlState.get();
	}

	public String showTransactionReadOnly() {
		return jdbcTemplate.queryForObject("SHOW transaction_read_only", String.class);
	}

	/**
	 * PostgreSQL backend process id for the connection currently used by this template.
	 * Used with Hikari pool-size=1 tests to prove physical connection reuse.
	 */
	public long backendPid() {
		Long pid = jdbcTemplate.queryForObject("SELECT pg_backend_pid()", Long.class);
		if (pid == null) {
			throw new IllegalStateException("pg_backend_pid() returned null");
		}
		return pid;
	}

	public int countRows() {
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM readonly_probe", Integer.class);
		return count != null ? count : 0;
	}

	public void selectOne() {
		jdbcTemplate.queryForObject("SELECT 1", Integer.class);
	}

	public void insertRow(String note) {
		jdbcTemplate.update("INSERT INTO readonly_probe(id, note) VALUES (?, ?)", UUID.randomUUID(), note);
	}

	/**
	 * Joins the caller's transaction (REQUIRED). Must not open a writable bypass.
	 */
	@Transactional
	public void insertInRequiredTransaction(String note) {
		insertRow(note);
	}

	@Transactional
	public void insertInWritableTransaction(String note) {
		insertRow(note);
	}

	@Transactional(readOnly = true)
	public String showReadOnlyInsideRequiredReadOnly() {
		return showTransactionReadOnly();
	}

	public static String extractSqlState(Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof SQLException sqlException && sqlException.getSQLState() != null) {
				return sqlException.getSQLState();
			}
			if (current instanceof DataAccessException && current.getCause() != null) {
				current = current.getCause();
				continue;
			}
			current = current.getCause();
		}
		return null;
	}
}
