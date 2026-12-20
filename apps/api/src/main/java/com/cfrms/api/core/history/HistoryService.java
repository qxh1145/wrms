package com.cfrms.api.core.history;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.pagination.PageResult;

import tools.jackson.databind.json.JsonMapper;

/**
 * Sole writer for {@code history_event} (AD-9, AD-25 rule 2). Always requires an active
 * transaction ({@link Propagation#MANDATORY}) so history commits atomically with domain writes.
 */
@Service
public class HistoryService {

	private final HistoryEventRepository repository;
	private final JdbcClient jdbcClient;
	private final JsonMapper jsonMapper;
	private final Clock clock;

	HistoryService(
		HistoryEventRepository repository,
		JdbcClient jdbcClient,
		JsonMapper jsonMapper,
		Clock clock
	) {
		this.repository = repository;
		this.jdbcClient = jdbcClient;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public UUID record(
		HistoryScope scope,
		HistoryActor actor,
		UUID reportGroupId,
		List<UUID> affectedReportIds,
		HistoryEventPayload payload
	) {
		Objects.requireNonNull(scope, "scope");
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(payload, "payload");

		if (scope == HistoryScope.CASE && reportGroupId == null) {
			throw new IllegalArgumentException("CASE history event requires reportGroupId");
		}
		if (scope != HistoryScope.CASE && reportGroupId != null) {
			throw new IllegalArgumentException(scope + " history event must not carry reportGroupId");
		}

		String affectedJson = scope == HistoryScope.CASE
			? jsonMapper.writeValueAsString(affectedReportIds == null ? List.of() : List.copyOf(affectedReportIds))
			: null;
		String payloadJson = jsonMapper.writeValueAsString(payload);

		UUID eventId = UUID.randomUUID();
		Instant occurredAt = Instant.now(clock);
		HistoryEventEntity entity = new HistoryEventEntity(
			eventId,
			payload.eventType(),
			scope,
			actor.type(),
			actor.userId(),
			reportGroupId,
			affectedJson,
			occurredAt,
			payloadJson
		);
		repository.save(entity);
		return eventId;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public UUID recordCase(
		HistoryActor actor,
		UUID reportGroupId,
		List<UUID> affectedReportIds,
		HistoryEventPayload payload
	) {
		return record(HistoryScope.CASE, actor, reportGroupId, affectedReportIds, payload);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public UUID recordConfig(HistoryActor actor, HistoryEventPayload payload) {
		return record(HistoryScope.CONFIG, actor, null, null, payload);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public UUID recordAccount(HistoryActor actor, HistoryEventPayload payload) {
		return record(HistoryScope.ACCOUNT, actor, null, null, payload);
	}

	/**
	 * Reads {@code ACCOUNT}-scoped history events ordered newest first ({@code occurred_at DESC, id DESC}).
	 * Intentionally unannotated so callers wrap reads in {@code @Transactional(readOnly = true)} use cases
	 * (AD-27 rule 4).
	 */
	public PageResult<AccountHistoryEvent> findAccountEvents(int page, int pageSize) {
		if (page < 1) {
			throw new IllegalArgumentException("page must be >= 1");
		}
		if (pageSize < 1) {
			throw new IllegalArgumentException("pageSize must be >= 1");
		}
		long offsetLong = (long) (page - 1) * pageSize;
		if (offsetLong > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("page offset exceeds supported range");
		}
		int offset = (int) offsetLong;

		Long totalCount = jdbcClient.sql("""
			SELECT COUNT(*)
			FROM history_event
			WHERE scope = 'ACCOUNT'
			""")
			.query(Long.class)
			.single();
		long total = totalCount == null ? 0L : totalCount;
		if (total == 0L) {
			return new PageResult<>(page, pageSize, List.of(), 0L);
		}

		List<AccountHistoryEvent> items = jdbcClient.sql("""
			SELECT id,
			       event_type,
			       actor_type,
			       actor_user_id,
			       payload ->> 'targetUserId' AS target_user_id,
			       occurred_at
			FROM history_event
			WHERE scope = 'ACCOUNT'
			ORDER BY occurred_at DESC, id DESC
			LIMIT :limit OFFSET :offset
			""")
			.param("limit", pageSize)
			.param("offset", offset)
			.query((rs, rowNum) -> {
				OffsetDateTime occurredAt = rs.getObject("occurred_at", OffsetDateTime.class);
				return new AccountHistoryEvent(
					rs.getObject("id", UUID.class),
					HistoryEventType.valueOf(rs.getString("event_type")),
					HistoryActorType.valueOf(rs.getString("actor_type")),
					rs.getObject("actor_user_id", UUID.class),
					parseUuidOrNull(rs.getString("target_user_id")),
					occurredAt == null ? null : occurredAt.toInstant()
				);
			})
			.list();

		return new PageResult<>(page, pageSize, items, total);
	}

	private static UUID parseUuidOrNull(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		try {
			return UUID.fromString(raw.trim());
		}
		catch (IllegalArgumentException ex) {
			return null;
		}
	}
}
