package com.cfrms.api.core.settings;

import java.util.Locale;

/**
 * Deployment-selected resident phone source (AD-6 rule 4, AD-16 rule 4).
 * Story 1.9 implements {@link #ZALO} only; {@link #SELF_ENTRY} remains on the enum
 * so configuration names stay aligned with architecture, but startup rejects it
 * until that deferred path is implemented.
 */
public enum ResidentPhoneSource {

	ZALO,
	SELF_ENTRY;

	/**
	 * Parses {@code cfrms.deployment.resident-phone-source}. Blank defaults to {@link #ZALO}.
	 */
	public static ResidentPhoneSource parse(String raw) {
		if (raw == null || raw.isBlank()) {
			return ZALO;
		}
		String normalized = raw.trim().toUpperCase(Locale.ROOT);
		if (ZALO.name().equals(normalized)) {
			return ZALO;
		}
		if (SELF_ENTRY.name().equals(normalized)) {
			throw new IllegalStateException(
				"CFRMS_RESIDENT_PHONE_SOURCE=SELF_ENTRY is deferred and not implemented in this release. Use ZALO."
			);
		}
		throw new IllegalStateException(
			"Invalid cfrms.deployment.resident-phone-source (CFRMS_RESIDENT_PHONE_SOURCE): " + raw.trim()
		);
	}
}
