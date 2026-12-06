package com.cfrms.api.core.idempotency;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Schema anchor for {@code idempotency_key}. Writes go through {@link IdempotencyService}
 * using {@code INSERT ... ON CONFLICT DO NOTHING} inside the active use-case transaction (AD-19).
 */
@Entity
@Table(name = "idempotency_key")
class IdempotencyKeyEntity {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@Column(name = "account_id", nullable = false)
	private UUID accountId;

	@Column(name = "command_name", nullable = false)
	private String commandName;

	@Column(name = "idempotency_key", nullable = false)
	private String idempotencyKey;

	@Column(name = "request_hash", nullable = false)
	private String requestHash;

	@Column(name = "resource_id")
	private UUID resourceId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected IdempotencyKeyEntity() {
	}
}
