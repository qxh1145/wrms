package com.cfrms.api.core.notification;

import java.util.List;

/**
 * Rendered Vietnamese notification copy produced at read time (Story 9.1 / AD-10 rule 2).
 */
public record NotificationCopy(String title, String body, List<String> imageUrls) {

	public NotificationCopy {
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("Notification copy title must not be blank");
		}
		if (body == null || body.isBlank()) {
			throw new IllegalArgumentException("Notification copy body must not be blank");
		}
		if (imageUrls == null || imageUrls.isEmpty()) {
			imageUrls = List.of();
		}
		else {
			for (String url : imageUrls) {
				if (url == null || url.isBlank()) {
					throw new IllegalArgumentException("Notification copy imageUrls must not contain blank entries");
				}
			}
			imageUrls = List.copyOf(imageUrls);
		}
	}

	public static NotificationCopy textOnly(String title, String body) {
		return new NotificationCopy(title, body, List.of());
	}

	public NotificationCopy withoutImages() {
		return imageUrls.isEmpty() ? this : new NotificationCopy(title, body, List.of());
	}
}
