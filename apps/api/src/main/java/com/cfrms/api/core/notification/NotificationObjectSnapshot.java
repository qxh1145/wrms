package com.cfrms.api.core.notification;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Live object data supplied by the owning module at read time for notification copy rendering
 * (Story 9.1 / AD-10 rule 2). {@link Hidden} and {@link OutOfScope} intentionally carry no
 * attributes and no image URLs so restricted data cannot leak into fallback copy.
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
		return Hidden.INSTANCE;
	}

	static OutOfScope outOfScope() {
		return OutOfScope.INSTANCE;
	}

	record Visible(Map<String, String> attributes, List<String> signedImageUrls)
		implements NotificationObjectSnapshot {

		public Visible {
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
			attributes = Collections.unmodifiableMap(copy);

			if (signedImageUrls == null || signedImageUrls.isEmpty()) {
				signedImageUrls = List.of();
			}
			else {
				List<String> normalizedUrls = new java.util.ArrayList<>(signedImageUrls.size());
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

	record Hidden() implements NotificationObjectSnapshot {

		static final Hidden INSTANCE = new Hidden();

		@Override
		public NotificationTargetVisibility visibility() {
			return NotificationTargetVisibility.HIDDEN;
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
