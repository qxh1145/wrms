package com.cfrms.api.integrations.zalo;

import java.util.Objects;

/**
 * Outcome of exchanging a Mini App phone token via Zalo Graph {@code /v2.0/me/info}
 * (Story 1.9 / AD-6). {@link Verified} holds the raw Graph number; callers must not log it.
 */
public sealed interface ZaloPhoneResult {

	record Verified(String rawNumber) implements ZaloPhoneResult {
		public Verified {
			Objects.requireNonNull(rawNumber, "rawNumber");
			if (rawNumber.isBlank()) {
				throw new IllegalArgumentException("rawNumber must not be blank");
			}
		}

		@Override
		public String toString() {
			return "Verified[rawNumber=[REDACTED]]";
		}
	}

	record InvalidToken() implements ZaloPhoneResult {
	}

	record Unavailable() implements ZaloPhoneResult {
	}
}
