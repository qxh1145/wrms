package com.cfrms.api.core.health;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Runs {@code SELECT 1} with a statement query timeout. Failures become health DOWN,
 * not application exceptions.
 */
@Component
public class JdbcDatabaseHealthProbe implements DatabaseHealthProbe {

	private static final Logger log = LoggerFactory.getLogger(JdbcDatabaseHealthProbe.class);

	private static final int QUERY_TIMEOUT_SECONDS = 3;

	private final JdbcTemplate jdbcTemplate;

	public JdbcDatabaseHealthProbe(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
		this.jdbcTemplate.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
	}

	@Override
	public boolean isAvailable() {
		try {
			Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
			return result != null && result == 1;
		}
		catch (Exception ex) {
			log.warn("Database health probe failed: {}", ex.toString());
			return false;
		}
	}
}
