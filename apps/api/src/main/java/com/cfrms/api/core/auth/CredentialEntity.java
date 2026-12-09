package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Staff password credential owned exclusively by {@code core/auth} (AD-27 rule 1, NFR-5).
 */
@Entity
@Table(name = "credential")
class CredentialEntity {

	@Id
	@Column(name = "user_id", nullable = false, updatable = false)
	private UUID userId;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Column(name = "must_change_password", nullable = false)
	private boolean mustChangePassword;

	@Column(name = "failed_attempts", nullable = false)
	private int failedAttempts;

	@Column(name = "locked_until")
	private Instant lockedUntil;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected CredentialEntity() {
	}

	CredentialEntity(
		UUID userId,
		String passwordHash,
		boolean mustChangePassword,
		int failedAttempts,
		Instant lockedUntil,
		Instant createdAt,
		Instant updatedAt
	) {
		this.userId = userId;
		this.passwordHash = passwordHash;
		this.mustChangePassword = mustChangePassword;
		this.failedAttempts = failedAttempts;
		this.lockedUntil = lockedUntil;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	UUID getUserId() {
		return userId;
	}

	String getPasswordHash() {
		return passwordHash;
	}

	boolean isMustChangePassword() {
		return mustChangePassword;
	}

	int getFailedAttempts() {
		return failedAttempts;
	}

	Instant getLockedUntil() {
		return lockedUntil;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Instant getUpdatedAt() {
		return updatedAt;
	}

	@Override
	public String toString() {
		return "CredentialEntity[userId=" + userId
			+ ", mustChangePassword=" + mustChangePassword
			+ ", failedAttempts=" + failedAttempts
			+ ", lockedUntil=" + lockedUntil + "]";
	}
}
