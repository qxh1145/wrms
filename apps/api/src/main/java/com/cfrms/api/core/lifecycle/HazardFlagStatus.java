package com.cfrms.api.core.lifecycle;

/**
 * Lifecycle states of a {@code hazard_flag} (PRD §4.1, Consistency Conventions).
 */
public enum HazardFlagStatus {
	PENDING,
	CONFIRMED,
	REMOVED,
	RESOLVED
}
