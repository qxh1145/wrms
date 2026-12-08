package com.cfrms.api.core.notification;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Private JPA entity for {@code notification}. Owned solely by {@code core/notification}
 * (AD-10 rule 1, AD-27 rule 1).
 */
@Entity
@Table(name = "notification")
class NotificationEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "recipient_id", nullable = false, updatable = false)
	private UUID recipientId;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false, updatable = false)
	private NotificationType type;

	@Column(name = "object_id", nullable = false)
	private UUID objectId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "params", nullable = false, columnDefinition = "jsonb")
	private String params;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "read_at")
	private Instant readAt;

	@Column(name = "pushed_at")
	private Instant pushedAt;

	@Column(name = "push_claimed_until")
	private Instant pushClaimedUntil;

	@Column(name = "push_attempts", nullable = false)
	private int pushAttempts;

	@Column(name = "next_push_attempt_at")
	private Instant nextPushAttemptAt;

	@Column(name = "push_abandoned_at")
	private Instant pushAbandonedAt;

	protected NotificationEntity() {
	}

	NotificationEntity(
		UUID id,
		UUID recipientId,
		NotificationType type,
		UUID objectId,
		String params,
		Instant createdAt
	) {
		this.id = id;
		this.recipientId = recipientId;
		this.type = type;
		this.objectId = objectId;
		this.params = params;
		this.createdAt = createdAt;
		this.pushAttempts = 0;
	}

	UUID getId() {
		return id;
	}

	UUID getRecipientId() {
		return recipientId;
	}

	NotificationType getType() {
		return type;
	}

	UUID getObjectId() {
		return objectId;
	}

	String getParams() {
		return params;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Instant getReadAt() {
		return readAt;
	}

	Instant getPushedAt() {
		return pushedAt;
	}

	Instant getPushClaimedUntil() {
		return pushClaimedUntil;
	}

	int getPushAttempts() {
		return pushAttempts;
	}

	Instant getNextPushAttemptAt() {
		return nextPushAttemptAt;
	}

	Instant getPushAbandonedAt() {
		return pushAbandonedAt;
	}

	void updatePayload(UUID objectId, String params) {
		this.objectId = objectId;
		this.params = params;
	}

	void claimPushUntil(Instant until) {
		this.pushClaimedUntil = until;
	}

	void markPushed(Instant pushedAt) {
		if (this.pushedAt == null) {
			this.pushedAt = pushedAt;
		}
		this.pushClaimedUntil = null;
		this.nextPushAttemptAt = null;
	}

	void clearPushClaim() {
		this.pushClaimedUntil = null;
	}

	void recordRetryablePushFailure(Instant nextAttemptAt) {
		this.pushAttempts += 1;
		this.nextPushAttemptAt = nextAttemptAt;
		this.pushClaimedUntil = null;
	}

	void abandonPush(Instant abandonedAt) {
		this.pushAttempts += 1;
		if (this.pushAbandonedAt == null) {
			this.pushAbandonedAt = abandonedAt;
		}
		this.nextPushAttemptAt = null;
		this.pushClaimedUntil = null;
	}
}
