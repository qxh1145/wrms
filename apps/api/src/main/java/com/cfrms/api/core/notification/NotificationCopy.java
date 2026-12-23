package com.cfrms.api.core.notification;

import java.util.List;

/**
 * Rendered Vietnamese notification copy produced at read time (Story 9.1 / AD-10 rule 2 &amp; rule 7).
 *
 * <p>{@code targetAccessible} tells list endpoints (Stories 9.3, 9.6, 9.8) whether they may attach
 * a navigation link to the referenced target object. Inaccessible copy never carries image URLs.
 */
public record NotificationCopy(
	String title,
	String body,
	List<String> imageUrls,
	boolean targetAccessible
) {

	public NotificationCopy(String title, String body, List<String> imageUrls) {
		this(title, body, imageUrls, true);
	}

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
		if (!targetAccessible && !imageUrls.isEmpty()) {
			throw new IllegalArgumentException("Inaccessible notification copy must not include imageUrls");
		}
	}

	public static NotificationCopy textOnly(String title, String body) {
		return new NotificationCopy(title, body, List.of(), true);
	}

	public static NotificationCopy inaccessible(String title, String body) {
		return new NotificationCopy(title, body, List.of(), false);
	}

	public NotificationCopy withoutImages() {
		return imageUrls.isEmpty() ? this : new NotificationCopy(title, body, List.of(), targetAccessible);
	}

	public NotificationCopy withTargetAccessible(boolean accessible) {
		if (accessible) {
			return targetAccessible ? this : new NotificationCopy(title, body, imageUrls, true);
		}
		return !targetAccessible && imageUrls.isEmpty()
			? this
			: new NotificationCopy(title, body, List.of(), false);
	}
}
