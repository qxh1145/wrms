package com.cfrms.api.core.idempotency;

import java.util.Objects;
import java.util.UUID;

/**
 * Result of claiming a client-supplied {@code Idempotency-Key} inside a use-case transaction (AD-19).
 */
public sealed interface IdempotencyOutcome permits IdempotencyOutcome.Claimed, IdempotencyOutcome.Replayed {

	default boolean isReplay() {
		return this instanceof Replayed;
	}

	record Claimed(UUID claimId) implements IdempotencyOutcome {

		public Claimed {
			Objects.requireNonNull(claimId, "claimId");
		}
	}

	record Replayed(UUID resourceId) implements IdempotencyOutcome {

		public Replayed {
			Objects.requireNonNull(resourceId, "resourceId");
		}
	}
}
