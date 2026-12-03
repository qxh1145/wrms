package com.cfrms.api.core.lifecycle;

/**
 * Lifecycle states of a {@code task} (PRD §4.1, Consistency Conventions).
 */
public enum TaskStatus {
	ASSIGNED,
	ACCEPTED,
	DECLINED,
	SUBMITTED,
	APPROVED,
	RETURNED,
	CANCELLED,
	ON_HOLD
}
