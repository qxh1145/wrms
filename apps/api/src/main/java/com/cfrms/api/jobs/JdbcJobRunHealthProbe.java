package com.cfrms.api.jobs;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.cfrms.api.core.health.JobHealthSummary;
import com.cfrms.api.core.health.JobRunHealthProbe;
import com.cfrms.api.core.health.JobRunStatus;

/**
 * Reads the latest {@code job_run} record per job type using indexed {@code LATERAL LIMIT 1}
 * lookups for {@code GET /api/v1/health} (Story 0.11 / AD-13 rule 6).
 */
@Component
class JdbcJobRunHealthProbe implements JobRunHealthProbe {

	private static final String KNOWN_JOB_NAMES = Arrays.stream(JobAdvisoryLock.values())
		.map(JobAdvisoryLock::name)
		.collect(Collectors.joining(","));

	private final JdbcClient jdbcClient;

	JdbcJobRunHealthProbe(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	@Override
	public List<JobHealthSummary> latestJobRuns() {
		return jdbcClient.sql("""
			SELECT latest.job_name,
			       latest.status,
			       latest.started_at,
			       latest.finished_at
			FROM unnest(string_to_array(:jobNames, ',')) AS j(job_name)
			CROSS JOIN LATERAL (
			    SELECT jr.job_name,
			           jr.status,
			           jr.started_at,
			           jr.finished_at
			    FROM job_run jr
			    WHERE jr.job_name = j.job_name
			    ORDER BY jr.started_at DESC, jr.id DESC
			    LIMIT 1
			) latest
			ORDER BY latest.job_name ASC
			""")
			.param("jobNames", KNOWN_JOB_NAMES)
			.query((rs, rowNum) -> new JobHealthSummary(
				rs.getString("job_name"),
				JobRunStatus.valueOf(rs.getString("status")),
				rs.getObject("started_at", OffsetDateTime.class).toInstant(),
				rs.getObject("finished_at", OffsetDateTime.class).toInstant()
			))
			.list();
	}
}
