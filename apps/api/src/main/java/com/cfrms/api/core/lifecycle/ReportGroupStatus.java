package com.cfrms.api.core.lifecycle;

/**
 * Lifecycle states of a {@code report_group} aggregate (PRD §4.1, Consistency Conventions).
 */
public enum ReportGroupStatus {
	SUBMITTED,
	RECEIVED,
	IN_PROGRESS,
	COMPLETED,
	REJECTED,
	CLOSED,
	MERGED
}
