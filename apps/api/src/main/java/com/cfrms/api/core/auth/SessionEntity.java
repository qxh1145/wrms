package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Server-side session row owned exclusively by {@code core/auth} (AD-5, AD-27 rule 1).
 * Only the token hash is persisted.
 */
@Entity
@Table(name = "session")
class SessionEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "user_id", nullable = false, updatable = false)
	private UUID userId;

	@Column(name = "token_hash", nullable = false, unique = true)
	private String tokenHash;

	@Convert(converter = ClientTypeConverter.class)
	@Column(name = "client_type", nullable = false, updatable = false)
	private ClientType clientType;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "last_active_at", nullable = false)
	private Instant lastActiveAt;

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	@Column(name = "max_expires_at", nullable = false, updatable = false)
	private Instant maxExpiresAt;

	protected SessionEntity() {
	}

	SessionEntity(UUID id, UUID userId, String tokenHash, ClientType clientType,
			Instant createdAt, Instant lastActiveAt, Instant expiresAt, Instant maxExpiresAt) {
		this.id = id;
		this.userId = userId;
		this.tokenHash = tokenHash;
		this.clientType = clientType;
		this.createdAt = createdAt;
		this.lastActiveAt = lastActiveAt;
		this.expiresAt = expiresAt;
		this.maxExpiresAt = maxExpiresAt;
	}

	UUID getId() {
		return id;
	}

	UUID getUserId() {
		return userId;
	}

	String getTokenHash() {
		return tokenHash;
	}

	ClientType getClientType() {
		return clientType;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Instant getLastActiveAt() {
		return lastActiveAt;
	}

	Instant getExpiresAt() {
		return expiresAt;
	}

	Instant getMaxExpiresAt() {
		return maxExpiresAt;
	}

	void touch(Instant activeAt, Instant newExpiresAt) {
		this.lastActiveAt = activeAt;
		this.expiresAt = newExpiresAt;
	}

	void rotateToken(String newTokenHash) {
		this.tokenHash = newTokenHash;
	}
}
