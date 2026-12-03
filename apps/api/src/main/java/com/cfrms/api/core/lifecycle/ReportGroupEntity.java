package com.cfrms.api.core.lifecycle;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Aggregate root JPA entity for {@code report_group}. Package-private so only
 * {@code core/lifecycle} can read or mutate this entity directly (AD-7 rule 1, AD-27 rule 1).
 */
@Entity
@Table(name = "report_group")
class ReportGroupEntity {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private ReportGroupStatus status;

	@Column(name = "merged_into_id")
	private UUID mergedIntoId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected ReportGroupEntity() {
	}

	ReportGroupEntity(
		UUID id,
		ReportGroupStatus status,
		UUID mergedIntoId,
		Instant createdAt,
		Instant updatedAt
	) {
		this.id = id;
		this.status = status;
		this.mergedIntoId = mergedIntoId;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	UUID getId() {
		return id;
	}

	ReportGroupStatus getStatus() {
		return status;
	}

	UUID getMergedIntoId() {
		return mergedIntoId;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Instant getUpdatedAt() {
		return updatedAt;
	}

	void updateStatus(ReportGroupStatus nextStatus, Instant now) {
		this.status = nextStatus;
		this.updatedAt = now;
	}

	ReportGroupSnapshot toSnapshot() {
		return new ReportGroupSnapshot(id, status, mergedIntoId, createdAt, updatedAt);
	}
}
