package com.cfrms.api.core.history;

import java.util.Objects;
import java.util.UUID;

/**
 * Typed actor identity recorded on {@code history_event} rows (AD-9).
 */
public record HistoryActor(HistoryActorType type, UUID userId) {

	public HistoryActor {
		Objects.requireNonNull(type, "type");
		if (type == HistoryActorType.USER && userId == null) {
			throw new IllegalArgumentException("USER history actor requires a non-null userId");
		}
		if (type != HistoryActorType.USER && userId != null) {
			throw new IllegalArgumentException(type + " history actor must not carry a userId");
		}
	}

	public static HistoryActor user(UUID userId) {
		return new HistoryActor(HistoryActorType.USER, Objects.requireNonNull(userId, "userId"));
	}

	public static HistoryActor system() {
		return new HistoryActor(HistoryActorType.SYSTEM, null);
	}

	public static HistoryActor ai() {
		return new HistoryActor(HistoryActorType.AI, null);
	}
}
