package com.cfrms.api.core.history;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Sole writer for {@code history_event} (AD-9, AD-25 rule 2). Always requires an active
 * transaction ({@link Propagation#MANDATORY}) so history commits atomically with domain writes.
 */
@Service
public class HistoryService {

	private final HistoryEventRepository repository;
	private final JsonMapper jsonMapper;
	private final Clock clock;

	HistoryService(HistoryEventRepository repository, JsonMapper jsonMapper, Clock clock) {
		this.repository = repository;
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
}
