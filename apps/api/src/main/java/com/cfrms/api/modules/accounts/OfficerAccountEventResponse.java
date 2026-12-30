package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.util.UUID;

import com.cfrms.api.core.history.HistoryActorType;
import com.cfrms.api.core.history.HistoryEventType;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Officer/Leader view of an {@code ACCOUNT}-scoped history event (Story 1.5, AD-2 rule 4).
 */
@Schema(name = "OfficerAccountEventResponse", description = "Account history event visible to WARD_OFFICER and WARD_LEADER")
public record OfficerAccountEventResponse(
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "History event ID")
	UUID id,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true, description = "Event type")
	HistoryEventType eventType,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true, description = "Actor category")
	HistoryActorType actorType,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Actor account ID when actorType is USER")
	UUID actorUserId,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Actor username when available")
	String actorUsername,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Actor full name when available")
	String actorFullName,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Target account ID")
	UUID targetUserId,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Target username when available")
	String targetUsername,
	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Target full name when available")
	String targetFullName,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Event timestamp in UTC (ISO-8601)")
	Instant occurredAt
) {
}
