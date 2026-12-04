package com.cfrms.api.core.history;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Append-only immutable JPA entity for {@code history_event}. Sole writer is
 * {@code core/history} (AD-9, AD-27 rule 1).
 */
@Entity
@Immutable
@Table(name = "history_event")
class HistoryEventEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(name = "event_type", nullable = false, updatable = false)
	private HistoryEventType eventType;

	@Enumerated(EnumType.STRING)
	@Column(name = "scope", nullable = false, updatable = false)
	private HistoryScope scope;

	@Enumerated(EnumType.STRING)
	@Column(name = "actor_type", nullable = false, updatable = false)
	private HistoryActorType actorType;

	@Column(name = "actor_user_id", updatable = false)
	private UUID actorUserId;

	@Column(name = "report_group_id", updatable = false)
	private UUID reportGroupId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "affected_report_ids", columnDefinition = "jsonb", updatable = false)
	private String affectedReportIds;

	@Column(name = "occurred_at", nullable = false, updatable = false)
	private Instant occurredAt;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "payload", nullable = false, columnDefinition = "jsonb", updatable = false)
	private String payload;

	protected HistoryEventEntity() {
	}

	HistoryEventEntity(
		UUID id,
		HistoryEventType eventType,
		HistoryScope scope,
		HistoryActorType actorType,
		UUID actorUserId,
		UUID reportGroupId,
		String affectedReportIds,
		Instant occurredAt,
		String payload
	) {
		this.id = id;
		this.eventType = eventType;
		this.scope = scope;
		this.actorType = actorType;
		this.actorUserId = actorUserId;
		this.reportGroupId = reportGroupId;
		this.affectedReportIds = affectedReportIds;
		this.occurredAt = occurredAt;
		this.payload = payload;
	}

	UUID getId() {
		return id;
	}

	HistoryEventType getEventType() {
		return eventType;
	}

	HistoryScope getScope() {
		return scope;
	}

	HistoryActorType getActorType() {
		return actorType;
	}

	UUID getActorUserId() {
		return actorUserId;
	}

	UUID getReportGroupId() {
		return reportGroupId;
	}

	String getAffectedReportIds() {
		return affectedReportIds;
	}

	Instant getOccurredAt() {
		return occurredAt;
	}

	String getPayload() {
		return payload;
	}
}
