package com.cfrms.api.modules.accounts;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Canonical Vietnamese mobile storage for Story 1.9 ZALO registration.
 * Graph returns the raw number; this class owns normalization (AD-6).
 */
public final class PhoneNumbers {

	private static final Pattern ZALO_RAW = Pattern.compile("^(\\+?84|0)\\d{9}$");

	private PhoneNumbers() {
	}

	/**
	 * Normalizes a Zalo Graph number to {@code 0} plus 9 digits.
	 * Whitespace is stripped before matching {@code ^(\\+?84|0)\\d{9}$}.
	 */
	public static Optional<String> normalizeFromZalo(String raw) {
		if (raw == null) {
			return Optional.empty();
		}
		String compact = raw.replaceAll("\\s+", "");
		if (!ZALO_RAW.matcher(compact).matches()) {
			return Optional.empty();
		}
		String digits = compact.startsWith("+") ? compact.substring(1) : compact;
		if (digits.startsWith("84")) {
			return Optional.of("0" + digits.substring(2));
		}
		return Optional.of(digits);
	}
}
