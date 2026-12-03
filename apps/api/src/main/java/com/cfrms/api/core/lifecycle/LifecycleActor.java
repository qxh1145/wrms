package com.cfrms.api.core.lifecycle;

import java.util.Objects;
import java.util.UUID;

import com.cfrms.api.core.history.HistoryActor;

/**
 * Decoupled actor value object passed into {@code core/lifecycle} commands (AD-7 rule 3).
 * Avoids direct coupling to {@code core/auth} before Story 0.7 is merged.
 */
public record LifecycleActor(LifecycleActorType type, UUID userId, String role) {

	public LifecycleActor {
		Objects.requireNonNull(type, "type");
		if (type == LifecycleActorType.USER) {
			Objects.requireNonNull(userId, "userId");
			if (role == null || role.isBlank()) {
				throw new IllegalArgumentException("USER lifecycle actor requires a non-blank role");
			}
		}
		else {
			if (userId != null) {
				throw new IllegalArgumentException(type + " lifecycle actor must not carry a userId");
			}
		}
	}

	public static LifecycleActor user(UUID userId, String role) {
		return new LifecycleActor(LifecycleActorType.USER, userId, role);
	}

	public static LifecycleActor system() {
		return new LifecycleActor(LifecycleActorType.SYSTEM, null, null);
	}

	public static LifecycleActor ai() {
		return new LifecycleActor(LifecycleActorType.AI, null, null);
	}

	public HistoryActor toHistoryActor() {
		return switch (type) {
			case USER -> HistoryActor.user(userId);
			case SYSTEM -> HistoryActor.system();
			case AI -> HistoryActor.ai();
		};
	}
}
