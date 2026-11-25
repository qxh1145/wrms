package com.cfrms.api.core.db;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Wraps GET and HEAD requests (except {@code /api/v1/health} and {@code /api/v1/files/**})
 * in a Spring-managed read-only transaction that is also marked read-only at the PostgreSQL
 * transaction level (AD-3, AD-27 rule 5). Uses {@link TransactionTemplate} (AD-25).
 * <p>
 * Registered only in the Spring Security filter chain (not as a servlet {@code FilterRegistrationBean}).
 * The request transaction is always rolled back: GET/HEAD must not commit writes, and rollback
 * clears aborted connections after PostgreSQL rejects a write (SQLSTATE 25006).
 */
@Component
public class ReadOnlyTransactionFilter extends OncePerRequestFilter {

	/**
	 * Request attribute set while a request is inside this filter's read-only transaction.
	 */
	public static final String ACTIVE_ATTRIBUTE = ReadOnlyTransactionFilter.class.getName() + ".ACTIVE";

	private final TransactionTemplate readOnlyTransactionTemplate;
	private final JdbcTemplate jdbcTemplate;

	public ReadOnlyTransactionFilter(PlatformTransactionManager transactionManager, JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
		this.readOnlyTransactionTemplate = new TransactionTemplate(transactionManager);
		this.readOnlyTransactionTemplate.setReadOnly(true);
		this.readOnlyTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String method = request.getMethod();
		if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
			return true;
		}
		return ReadOnlyTransactionPaths.isExcluded(pathWithinApplication(request));
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			readOnlyTransactionTemplate.executeWithoutResult(status -> {
				enforcePostgresTransactionReadOnly();
				request.setAttribute(ACTIVE_ATTRIBUTE, Boolean.TRUE);
				try {
					filterChain.doFilter(request, response);
				}
				catch (IOException | ServletException ex) {
					throw new ReadOnlyTransactionFilterException(ex);
				}
				finally {
					// Read-only request TX never commits business writes; always roll back so an
					// aborted PostgreSQL TX (e.g. after SQLSTATE 25006) is cleared cleanly.
					status.setRollbackOnly();
				}
			});
		}
		catch (ReadOnlyTransactionFilterException ex) {
			Throwable cause = ex.getCause();
			if (cause instanceof ServletException servletException) {
				throw servletException;
			}
			if (cause instanceof IOException ioException) {
				throw ioException;
			}
			throw ex;
		}
	}

	/**
	 * Issues {@code SET TRANSACTION READ ONLY} on the transaction-bound connection so
	 * {@code SHOW transaction_read_only} is {@code on} and writes fail with SQLSTATE 25006.
	 * Must run before application SQL. Uses {@code SET TRANSACTION} (not session-level
	 * {@code SET SESSION CHARACTERISTICS}) so pooled connections are not left read-only.
	 */
	private void enforcePostgresTransactionReadOnly() {
		jdbcTemplate.execute((Connection connection) -> {
			try (Statement statement = connection.createStatement()) {
				statement.execute("SET TRANSACTION READ ONLY");
			}
			catch (SQLException ex) {
				throw new IllegalStateException("Failed to set PostgreSQL transaction read-only", ex);
			}
			return null;
		});
	}

	static String pathWithinApplication(HttpServletRequest request) {
		String path = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
			path = path.substring(contextPath.length());
		}
		int query = path.indexOf('?');
		if (query >= 0) {
			path = path.substring(0, query);
		}
		if (path.isEmpty()) {
			return "/";
		}
		return path;
	}

	private static final class ReadOnlyTransactionFilterException extends RuntimeException {

		private ReadOnlyTransactionFilterException(Throwable cause) {
			super(cause);
		}
	}
}
