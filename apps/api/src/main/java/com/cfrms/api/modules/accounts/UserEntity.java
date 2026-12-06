package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.util.UUID;

import com.cfrms.api.core.auth.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Minimal user table owned exclusively by {@code modules/accounts} (AD-27 rule 1).
 * Epic 1 adds profile/phone/unit columns via Flyway migrations.
 */
@Entity
@Table(name = "\"user\"")
class UserEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false)
	private Role role;

	@Column(name = "locked_at")
	private Instant lockedAt;

	@Column(name = "zalo_id")
	private String zaloId;

	protected UserEntity() {
	}

	UserEntity(UUID id, Role role, Instant lockedAt, String zaloId) {
		this.id = id;
		this.role = role;
		this.lockedAt = lockedAt;
		this.zaloId = zaloId;
	}

	UUID getId() {
		return id;
	}

	Role getRole() {
		return role;
	}

	Instant getLockedAt() {
		return lockedAt;
	}

	String getZaloId() {
		return zaloId;
	}

	void lockAt(Instant lockedAt) {
		this.lockedAt = lockedAt;
	}

	void unlock() {
		this.lockedAt = null;
	}
}
