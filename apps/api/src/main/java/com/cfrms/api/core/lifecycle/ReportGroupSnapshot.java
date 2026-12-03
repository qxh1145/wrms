package com.cfrms.api.core.lifecycle;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable read-only projection of a {@code report_group} returned by lifecycle commands
 * so {@code ReportGroupEntity} never leaves {@code core/lifecycle} (AD-27 rule 1).
 */
public record ReportGroupSnapshot(
	UUID id,
	ReportGroupStatus status,
	UUID mergedIntoId,
	Instant createdAt,
	Instant updatedAt
) {
}
