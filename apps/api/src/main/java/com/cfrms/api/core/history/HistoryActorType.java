package com.cfrms.api.core.history;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Actor category stored on each {@code history_event} record (AD-9).
 */
@Schema(name = "HistoryActorType", description = "Actor category that triggered a history event")
public enum HistoryActorType {
	USER,
	SYSTEM,
	AI
}
