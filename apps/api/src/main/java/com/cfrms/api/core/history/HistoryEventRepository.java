package com.cfrms.api.core.history;

import java.util.UUID;

import org.springframework.data.repository.Repository;

/**
 * Append-only repository for {@link HistoryEventEntity}. Exposes {@code save} only;
 * updates and deletes are also blocked by PostgreSQL trigger (AD-9).
 */
interface HistoryEventRepository extends Repository<HistoryEventEntity, UUID> {

	HistoryEventEntity save(HistoryEventEntity entity);
}
