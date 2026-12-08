package com.cfrms.api.core.health;

import java.util.List;

/**
 * Queries the latest execution summary per background job without coupling {@code core} to
 * {@code jobs} (R1 ArchUnit boundary).
 */
public interface JobRunHealthProbe {

	List<JobHealthSummary> latestJobRuns();
}
