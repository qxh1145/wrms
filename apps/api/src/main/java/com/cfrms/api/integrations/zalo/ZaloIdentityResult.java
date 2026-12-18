package com.cfrms.api.integrations.zalo;

import java.util.Objects;

/**
 * Outcome of verifying a Zalo Mini App user access token against Zalo Graph {@code /v2.0/me}
 * (Story 1.8 / FR-1, AD-6, S0, S4).
 */
public sealed interface ZaloIdentityResult {

	record Verified(String zaloId) implements ZaloIdentityResult {
		public Verified {
			Objects.requireNonNull(zaloId, "zaloId");
			if (zaloId.isBlank()) {
				throw new IllegalArgumentException("zaloId must not be blank");
			}
		}
	}

	record InvalidToken() implements ZaloIdentityResult {
	}

	record Unavailable() implements ZaloIdentityResult {
	}
}
