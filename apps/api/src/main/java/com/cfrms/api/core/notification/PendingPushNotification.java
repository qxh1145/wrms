package com.cfrms.api.core.notification;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Claimed notification batch item handed from {@code core/notification} to {@code jobs/} for
 * out-of-transaction FCM delivery (AD-10 rule 4, AD-13 rule 6).
 */
public record PendingPushNotification(
	UUID notificationId,
	UUID recipientId,
	NotificationType type,
	UUID objectId,
	List<String> deviceTokens,
	int pushAttempts,
	Instant claimedUntil
) {

	public PendingPushNotification {
		Objects.requireNonNull(notificationId, "notificationId");
		Objects.requireNonNull(recipientId, "recipientId");
		Objects.requireNonNull(type, "type");
		Objects.requireNonNull(objectId, "objectId");
		deviceTokens = deviceTokens == null ? List.of() : List.copyOf(deviceTokens);
		Objects.requireNonNull(claimedUntil, "claimedUntil");
	}
}
