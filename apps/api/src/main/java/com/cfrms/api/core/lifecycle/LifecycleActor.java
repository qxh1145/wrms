package com.cfrms.api.core.lifecycle;

import java.util.Objects;
import java.util.UUID;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.history.HistoryActor;

/**
 * Typed actor identity passed into {@code core/lifecycle} commands (AD-7 rule 3).
 */
public record LifecycleActor(LifecycleActorType type, UUID userId, Role role) {

	public LifecycleActor {
		Objects.requireNonNull(type, "type");
		if (type == LifecycleActorType.USER) {
			Objects.requireNonNull(userId, "userId");
			Objects.requireNonNull(role, "role");
		}
		else {
			if (userId != null) {
				throw new IllegalArgumentException(type + " lifecycle actor must not carry a userId");
			}
			if (role != null) {
				throw new IllegalArgumentException(type + " lifecycle actor must not carry a role");
			}
		}
	}

	public static LifecycleActor user(UUID userId, Role role) {
		return new LifecycleActor(LifecycleActorType.USER, userId, role);
	}

	public static LifecycleActor from(AuthenticatedActor actor) {
		Objects.requireNonNull(actor, "actor");
		return user(actor.userId(), actor.role());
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
