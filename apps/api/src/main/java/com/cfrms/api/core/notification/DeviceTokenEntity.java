package com.cfrms.api.core.notification;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Private JPA entity for {@code device_token}. Owned solely by {@code core/notification}
 * (AD-10 rule 6, AD-27 rule 1).
 */
@Entity
@Table(name = "device_token")
class DeviceTokenEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "token", nullable = false, unique = true)
	private String token;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected DeviceTokenEntity() {
	}

	DeviceTokenEntity(UUID id, UUID userId, String token, Instant createdAt, Instant updatedAt) {
		this.id = id;
		this.userId = userId;
		this.token = token;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	UUID getId() {
		return id;
	}

	UUID getUserId() {
		return userId;
	}

	String getToken() {
		return token;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Instant getUpdatedAt() {
		return updatedAt;
	}

	void reassignTo(UUID userId, Instant updatedAt) {
		this.userId = userId;
		this.updatedAt = updatedAt;
	}
}
