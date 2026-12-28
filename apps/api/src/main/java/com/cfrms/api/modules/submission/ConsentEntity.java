package com.cfrms.api.modules.submission;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Resident personal data processing consent record (Story 2.1; owned by {@code modules/submission}).
 * Unique per {@code (user_id, version)}; original {@code consented_at} is preserved on replay.
 */
@Entity
@Table(name = "consent")
class ConsentEntity {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "version", nullable = false)
	private int version;

	@Column(name = "consented_at", nullable = false)
	private Instant consentedAt;

	protected ConsentEntity() {
	}

	ConsentEntity(UUID id, UUID userId, int version, Instant consentedAt) {
		this.id = id;
		this.userId = userId;
		this.version = version;
		this.consentedAt = consentedAt;
	}

	UUID getId() {
		return id;
	}

	UUID getUserId() {
		return userId;
	}

	int getVersion() {
		return version;
	}

	Instant getConsentedAt() {
		return consentedAt;
	}
}
