package com.cfrms.api.core.history;

import java.time.Instant;
import java.util.UUID;

/**
 * Projection of an {@code ACCOUNT}-scoped {@code history_event} row returned by
 * {@link HistoryService#findAccountEvents(int, int)} (AD-9, Story 1.5).
 */
public record AccountHistoryEvent(
	UUID id,
	HistoryEventType eventType,
	HistoryActorType actorType,
	UUID actorUserId,
	UUID targetUserId,
	Instant occurredAt
) {
}
