package com.cfrms.api.integrations.push;

import java.util.Objects;
import java.util.UUID;

/**
 * Outbound push message payload sent through FCM HTTP v1 (AD-10 rule 5).
 * Deliberately excludes free-text descriptions, addresses, names, and reasons.
 */
public record PushNotificationRequest(
	UUID notificationId,
	String type,
	UUID objectId,
	String title,
	boolean highPriority,
	String androidChannelId,
	String deviceToken
) {

	public PushNotificationRequest {
		Objects.requireNonNull(notificationId, "notificationId");
		if (type == null || type.isBlank()) {
			throw new IllegalArgumentException("type must not be blank");
		}
		Objects.requireNonNull(objectId, "objectId");
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("title must not be blank");
		}
		if (androidChannelId == null || androidChannelId.isBlank()) {
			throw new IllegalArgumentException("androidChannelId must not be blank");
		}
		if (deviceToken == null || deviceToken.isBlank()) {
			throw new IllegalArgumentException("deviceToken must not be blank");
		}
	}
}
