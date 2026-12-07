package com.cfrms.api.jobs;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.cfrms.api.core.health.JobHealthSummary;
import com.cfrms.api.core.health.JobRunHealthProbe;
import com.cfrms.api.core.health.JobRunStatus;

/**
 * Reads the latest {@code job_run} record per job type for {@code GET /api/v1/health}
 * (Story 0.11 / AD-13 rule 6).
 */
@Component
class JdbcJobRunHealthProbe implements JobRunHealthProbe {

	private final JdbcClient jdbcClient;

	JdbcJobRunHealthProbe(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	@Override
	public List<JobHealthSummary> latestJobRuns() {
		return jdbcClient.sql("""
			SELECT DISTINCT ON (job_name)
			       job_name,
			       status,
			       started_at,
			       finished_at,
			       processed_count
			FROM job_run
			ORDER BY job_name ASC, started_at DESC, id DESC
			""")
			.query((rs, rowNum) -> new JobHealthSummary(
				rs.getString("job_name"),
				JobRunStatus.valueOf(rs.getString("status")),
				rs.getObject("started_at", OffsetDateTime.class).toInstant(),
				rs.getObject("finished_at", OffsetDateTime.class).toInstant(),
				rs.getInt("processed_count")
			))
			.list();
	}
}
