package com.cfrms.api.core.idempotency;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sole writer for {@code idempotency_key} (AD-19, AD-25 rule 2).
 * <p>
 * {@link #claim} MUST be called as the first database statement inside the use-case transaction
 * so {@code INSERT ... ON CONFLICT DO NOTHING} runs before state checks and rolls back cleanly
 * if the use case fails. Every caller receiving {@link IdempotencyOutcome.Claimed} MUST invoke
 * {@link #recordResourceId(UUID, UUID)} before committing so replays never observe a {@code null}
 * {@code resource_id}.
 */
@Service
public class IdempotencyService {

	private static final HexFormat HEX_FORMAT = HexFormat.of();

	private final JdbcClient jdbcClient;
	private final JsonMapper jsonMapper;
	private final Clock clock;
	private final IdempotencyProperties properties;

	IdempotencyService(
		JdbcClient jdbcClient,
		JsonMapper jsonMapper,
		Clock clock,
		IdempotencyProperties properties
	) {
		this.jdbcClient = jdbcClient;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
		this.properties = properties;
	}

	/**
	 * Claims an {@code Idempotency-Key} for {@code (accountId, commandName, idempotencyKey)}
	 * inside the caller's active transaction.
	 * <p>
	 * Callers receiving {@link IdempotencyOutcome.Claimed} MUST call {@link #recordResourceId}
	 * in the same transaction before committing; if an already-committed claim still has a
	 * {@code null} {@code resource_id}, a replay throws {@link IllegalStateException}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public IdempotencyOutcome claim(
		UUID accountId,
		String commandName,
		String idempotencyKey,
		Object requestPayload
	) {
		Objects.requireNonNull(accountId, "accountId");
		if (commandName == null || commandName.isBlank()) {
			throw new IllegalArgumentException("commandName must not be blank");
		}
		String validKey = IdempotencyHeaders.requireValidKey(idempotencyKey);
		Objects.requireNonNull(requestPayload, "requestPayload");

		String requestHash = hashPayload(requestPayload);
		UUID claimId = UUID.randomUUID();
		Instant now = Instant.now(clock);

		int inserted = jdbcClient.sql("""
			INSERT INTO idempotency_key (
				id, account_id, command_name, idempotency_key, request_hash, created_at
			) VALUES (
				:id, :accountId, :commandName, :idempotencyKey, :requestHash, :createdAt
			)
			ON CONFLICT (account_id, command_name, idempotency_key) DO NOTHING
			""")
			.param("id", claimId)
			.param("accountId", accountId)
			.param("commandName", commandName)
			.param("idempotencyKey", validKey)
			.param("requestHash", requestHash)
			.param("createdAt", OffsetDateTime.ofInstant(now, ZoneOffset.UTC))
			.update();

		if (inserted == 1) {
			return new IdempotencyOutcome.Claimed(claimId);
		}

		ExistingClaim existing = jdbcClient.sql("""
			SELECT request_hash, resource_id
			FROM idempotency_key
			WHERE account_id = :accountId
			  AND command_name = :commandName
			  AND idempotency_key = :idempotencyKey
			""")
			.param("accountId", accountId)
			.param("commandName", commandName)
			.param("idempotencyKey", validKey)
			.query((rs, rowNum) -> new ExistingClaim(
				rs.getString("request_hash"),
				rs.getObject("resource_id", UUID.class)
			))
			.single();

		if (!existing.requestHash().equals(requestHash)) {
			throw new BusinessException(ApiErrorCode.IDEMPOTENCY_KEY_REUSED, ApiErrorMessages.IDEMPOTENCY_KEY_REUSED);
		}
		if (existing.resourceId() == null) {
			throw new IllegalStateException(
				"Idempotency key already committed with null resource_id for command " + commandName
					+ "; callers must invoke recordResourceId() before committing"
			);
		}
		return new IdempotencyOutcome.Replayed(existing.resourceId());
	}

	/**
	 * Read-only lookup of a committed claim, for callers that must avoid expensive or quota-consuming
	 * work on a replay before they can open the claiming transaction (e.g. uploads).
	 * Returns empty when no committed claim with a {@code resource_id} exists yet; throws
	 * {@code IDEMPOTENCY_KEY_REUSED} when the key was used with a different payload.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public Optional<UUID> findReplay(
		UUID accountId,
		String commandName,
		String idempotencyKey,
		Object requestPayload
	) {
		Objects.requireNonNull(accountId, "accountId");
		if (commandName == null || commandName.isBlank()) {
			throw new IllegalArgumentException("commandName must not be blank");
		}
		String validKey = IdempotencyHeaders.requireValidKey(idempotencyKey);
		Objects.requireNonNull(requestPayload, "requestPayload");

		Optional<ExistingClaim> existing = jdbcClient.sql("""
			SELECT request_hash, resource_id
			FROM idempotency_key
			WHERE account_id = :accountId
			  AND command_name = :commandName
			  AND idempotency_key = :idempotencyKey
			""")
			.param("accountId", accountId)
			.param("commandName", commandName)
			.param("idempotencyKey", validKey)
			.query((rs, rowNum) -> new ExistingClaim(
				rs.getString("request_hash"),
				rs.getObject("resource_id", UUID.class)
			))
			.optional();

		if (existing.isEmpty()) {
			return Optional.empty();
		}
		if (!existing.get().requestHash().equals(hashPayload(requestPayload))) {
			throw new BusinessException(ApiErrorCode.IDEMPOTENCY_KEY_REUSED, ApiErrorMessages.IDEMPOTENCY_KEY_REUSED);
		}
		return Optional.ofNullable(existing.get().resourceId());
	}

	/**
	 * Records the created/affected {@code resourceId} on a claimed {@code idempotency_key} row
	 * inside the same transaction as {@link #claim}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void recordResourceId(UUID claimId, UUID resourceId) {
		Objects.requireNonNull(claimId, "claimId");
		Objects.requireNonNull(resourceId, "resourceId");

		int updated = jdbcClient.sql("""
			UPDATE idempotency_key
			SET resource_id = :resourceId
			WHERE id = :claimId
			""")
			.param("resourceId", resourceId)
			.param("claimId", claimId)
			.update();

		if (updated != 1) {
			throw new IllegalStateException("Expected 1 idempotency_key row for claimId " + claimId + ", updated " + updated);
		}
	}

	/**
	 * Deletes expired {@code idempotency_key} records older than the configured
	 * {@link IdempotencyProperties#ttl()}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int purgeExpiredKeys() {
		return deleteExpiredBefore(Instant.now(clock).minus(properties.ttl()));
	}

	/**
	 * Deletes up to {@code limit} expired {@code idempotency_key} records older than
	 * {@link IdempotencyProperties#ttl()} (AD-13, AD-19).
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int purgeExpiredKeys(int limit) {
		return deleteExpiredBefore(Instant.now(clock).minus(properties.ttl()), limit);
	}

	/**
	 * Deletes expired {@code idempotency_key} records created strictly before {@code cutoff}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int deleteExpiredBefore(Instant cutoff) {
		Objects.requireNonNull(cutoff, "cutoff");
		return jdbcClient.sql("""
			DELETE FROM idempotency_key
			WHERE created_at < :cutoff
			""")
			.param("cutoff", OffsetDateTime.ofInstant(cutoff, ZoneOffset.UTC))
			.update();
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public int deleteExpiredBefore(Instant cutoff, int limit) {
		Objects.requireNonNull(cutoff, "cutoff");
		if (limit <= 0) {
			return 0;
		}
		return jdbcClient.sql("""
			DELETE FROM idempotency_key
			WHERE id IN (
			    SELECT id
			    FROM idempotency_key
			    WHERE created_at < :cutoff
			    ORDER BY created_at ASC, id ASC
			    LIMIT :limit
			)
			""")
			.param("cutoff", OffsetDateTime.ofInstant(cutoff, ZoneOffset.UTC))
			.param("limit", limit)
			.update();
	}

	private String hashPayload(Object requestPayload) {
		byte[] canonicalBytes = jsonMapper.writer()
			.with(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
			.writeValueAsBytes(requestPayload);
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HEX_FORMAT.formatHex(digest.digest(canonicalBytes));
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 unavailable", ex);
		}
	}

	private record ExistingClaim(String requestHash, UUID resourceId) {
	}
}
