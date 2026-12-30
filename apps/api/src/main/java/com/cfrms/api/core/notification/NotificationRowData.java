package com.cfrms.api.core.notification;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Read-side projection of a {@code notification} row used outside {@code core/notification}
 * without leaking the package-private {@code NotificationEntity} (AD-27 rule 1 &amp; rule 2).
 */
public record NotificationRowData(
	UUID id,
	UUID recipientId,
	NotificationType type,
	UUID objectId,
	String paramsJson,
	Instant createdAt,
	Instant readAt
) {

	public NotificationRowData {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(recipientId, "recipientId");
		Objects.requireNonNull(type, "type");
		Objects.requireNonNull(objectId, "objectId");
		if (paramsJson == null || paramsJson.isBlank()) {
			throw new IllegalArgumentException("paramsJson must not be blank");
		}
		Objects.requireNonNull(createdAt, "createdAt");
	}
}
