package com.cfrms.api.core.lifecycle;

import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Shared internal {@code settleGroup} step (AD-7 rule 4 &amp; rule 9).
 * <p>
 * Story 0.8 installs this as the mandatory closing hook of every lifecycle command.
 * Derived {@code RECEIVED -> IN_PROGRESS} (Story 7.5), {@code IN_PROGRESS -> COMPLETED}
 * (Story 8.6), {@code citizenAnsweredAt}, and status-change notifications (Story 0.11 / Epic 9)
 * plug in here as their tables arrive.
 */
@Component
class GroupSettler {

	void settleGroup(ReportGroupEntity group, ReportGroupStatus initialStatus, LifecycleActor actor) {
		Objects.requireNonNull(group, "group");
		Objects.requireNonNull(initialStatus, "initialStatus");
		Objects.requireNonNull(actor, "actor");
		// Skeleton hook in Story 0.8; derived transitions are added in Stories 7.5 and 8.6.
	}
}
