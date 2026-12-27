package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.time.LocalDate;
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

	@Column(name = "username")
	private String username;

	@Column(name = "full_name")
	private String fullName;

	@Column(name = "unit_id")
	private UUID unitId;

	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;

	@Column(name = "phone")
	private String phone;

	@Column(name = "phone_verified", nullable = false)
	private boolean phoneVerified;

	@Column(name = "registered_at")
	private Instant registeredAt;

	@Column(name = "year_of_birth")
	private Integer yearOfBirth;

	@Column(name = "email")
	private String email;

	@Column(name = "avatar_image_id")
	private UUID avatarImageId;

	@Column(name = "position")
	private String position;

	protected UserEntity() {
	}

	UserEntity(UUID id, Role role, Instant lockedAt, String zaloId) {
		this(id, role, lockedAt, zaloId, null, null, null, null);
	}

	UserEntity(UUID id, Role role, Instant lockedAt, String zaloId, String username, String fullName) {
		this(id, role, lockedAt, zaloId, username, fullName, null, null);
	}

	UserEntity(
		UUID id,
		Role role,
		Instant lockedAt,
		String zaloId,
		String username,
		String fullName,
		UUID unitId
	) {
		this(id, role, lockedAt, zaloId, username, fullName, unitId, null);
	}

	UserEntity(
		UUID id,
		Role role,
		Instant lockedAt,
		String zaloId,
		String username,
		String fullName,
		UUID unitId,
		String position
	) {
		this.id = id;
		this.role = role;
		this.lockedAt = lockedAt;
		this.zaloId = zaloId;
		this.username = username;
		this.fullName = fullName;
		this.unitId = unitId;
		this.phoneVerified = false;
		this.position = position;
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

	String getUsername() {
		return username;
	}

	String getFullName() {
		return fullName;
	}

	UUID getUnitId() {
		return unitId;
	}

	Integer getYearOfBirth() {
		return yearOfBirth;
	}

	LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	String getPhone() {
		return phone;
	}

	String getEmail() {
		return email;
	}

	UUID getAvatarImageId() {
		return avatarImageId;
	}

	String getPosition() {
		return position;
	}

	void updateStaffProfile(String fullName, UUID unitId, String position) {
		this.fullName = fullName;
		this.unitId = unitId;
		this.position = position;
	}

	void updateOwnProfile(String fullName, Integer yearOfBirth, LocalDate dateOfBirth, String phone, String email) {
		this.fullName = fullName;
		this.yearOfBirth = yearOfBirth;
		this.dateOfBirth = dateOfBirth;
		this.phone = phone;
		this.email = email;
	}

	void updateFullName(String fullName) {
		this.fullName = fullName;
	}

	void updateAvatarImageId(UUID avatarImageId) {
		this.avatarImageId = avatarImageId;
	}

	boolean isPhoneVerified() {
		return phoneVerified;
	}

	Instant getRegisteredAt() {
		return registeredAt;
	}

	void lockAt(Instant lockedAt) {
		this.lockedAt = lockedAt;
	}

	void unlock() {
		this.lockedAt = null;
	}
}
