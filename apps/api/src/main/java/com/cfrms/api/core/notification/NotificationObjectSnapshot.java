package com.cfrms.api.core.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Live object data supplied by the owning module at read time for notification copy rendering
 * (Story 9.1 / AD-10 rule 2, AD-15 rule 2).
 *
 * <ul>
 *   <li>{@link Visible}: target is accessible and not field-redacted.</li>
 *   <li>{@link Hidden}: target remains in the caller's scope under AD-15 rule 2 (for example a
 *       {@code REJECTED} report where {@code hiddenAt} is set immediately on rejection). Only
 *       explicitly permitted non-hidden fields (category, area, rejection reason, timestamps) may
 *       be placed in {@code allowedAttributes}; description, exact coordinates, address, and image
 *       URLs are never carried here.</li>
 *   <li>{@link OutOfScope}: target is outside the caller's scope and carries no attributes and no
 *       image URLs.</li>
 * </ul>
 */
public sealed interface NotificationObjectSnapshot permits
	NotificationObjectSnapshot.Visible,
	NotificationObjectSnapshot.Hidden,
	NotificationObjectSnapshot.OutOfScope {

	NotificationTargetVisibility visibility();

	static Visible visible(Map<String, String> attributes) {
		return new Visible(attributes, List.of());
	}

	static Visible visible(Map<String, String> attributes, List<String> signedImageUrls) {
		return new Visible(attributes, signedImageUrls);
	}

	static Hidden hidden() {
		return Hidden.EMPTY;
	}

	static Hidden hidden(Map<String, String> allowedAttributes) {
		return allowedAttributes == null || allowedAttributes.isEmpty()
			? Hidden.EMPTY
			: new Hidden(allowedAttributes);
	}

	static OutOfScope outOfScope() {
		return OutOfScope.INSTANCE;
	}

	private static Map<String, String> normalizeAttributes(Map<String, String> attributes) {
		Map<String, String> copy = new LinkedHashMap<>();
		if (attributes != null) {
			for (Map.Entry<String, String> entry : attributes.entrySet()) {
				String rawKey = Objects.requireNonNull(entry.getKey(), "attribute key");
				String key = rawKey.strip();
				if (key.isEmpty()) {
					throw new IllegalArgumentException("attribute key must not be blank");
				}
				String value = entry.getValue();
				if (value != null) {
					String strippedValue = value.strip();
					if (!strippedValue.isEmpty()) {
						if (copy.containsKey(key)) {
							throw new IllegalArgumentException("duplicate attribute key after stripping: " + key);
						}
						copy.put(key, strippedValue);
					}
				}
			}
		}
		return Collections.unmodifiableMap(copy);
	}

	record Visible(Map<String, String> attributes, List<String> signedImageUrls)
		implements NotificationObjectSnapshot {

		public Visible {
			attributes = normalizeAttributes(attributes);

			if (signedImageUrls == null || signedImageUrls.isEmpty()) {
				signedImageUrls = List.of();
			}
			else {
				List<String> normalizedUrls = new ArrayList<>(signedImageUrls.size());
				for (String url : signedImageUrls) {
					if (url == null || url.isBlank()) {
						throw new IllegalArgumentException("signedImageUrls must not contain blank values");
					}
					normalizedUrls.add(url.strip());
				}
				signedImageUrls = List.copyOf(normalizedUrls);
			}
		}

		@Override
		public NotificationTargetVisibility visibility() {
			return NotificationTargetVisibility.VISIBLE;
		}

		public String attribute(String key) {
			return attributes.get(key);
		}
	}

	record Hidden(Map<String, String> allowedAttributes) implements NotificationObjectSnapshot {

		static final Hidden EMPTY = new Hidden(Map.of());

		public Hidden {
			allowedAttributes = normalizeAttributes(allowedAttributes);
		}

		@Override
		public NotificationTargetVisibility visibility() {
			return NotificationTargetVisibility.HIDDEN;
		}

		public String attribute(String key) {
			return allowedAttributes.get(key);
		}
	}

	record OutOfScope() implements NotificationObjectSnapshot {

		static final OutOfScope INSTANCE = new OutOfScope();

		@Override
		public NotificationTargetVisibility visibility() {
			return NotificationTargetVisibility.OUT_OF_SCOPE;
		}
	}
}
