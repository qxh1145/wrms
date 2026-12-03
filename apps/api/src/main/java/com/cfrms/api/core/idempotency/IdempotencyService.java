package com.cfrms.api.core.idempotency;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import tools.jackson.databind.json.JsonMapper;

/**
 * Sole writer for {@code idempotency_key} (AD-19, AD-25 rule 2).
 * <p>
 * {@link #claim} MUST be called as the first database statement inside the use-case transaction
 * so {@code INSERT ... ON CONFLICT DO NOTHING} runs before state checks and rolls back cleanly
 * if the use case fails.
 */
@Service
public class IdempotencyService {

	private static final HexFormat HEX_FORMAT = HexFormat.of();

	private final JdbcClient jdbcClient;
	private final JsonMapper jsonMapper;
	private final Clock clock;

	IdempotencyService(JdbcClient jdbcClient, JsonMapper jsonMapper, Clock clock) {
		this.jdbcClient = jdbcClient;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
	}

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
				:id, :accountId, :commandName, :idempotencyKey, :requestHash, CAST(:createdAt AS timestamptz)
			)
			ON CONFLICT (account_id, command_name, idempotency_key) DO NOTHING
			""")
			.param("id", claimId)
			.param("accountId", accountId)
			.param("commandName", commandName)
			.param("idempotencyKey", validKey)
			.param("requestHash", requestHash)
			.param("createdAt", now.toString())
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
		return new IdempotencyOutcome.Replayed(existing.resourceId());
	}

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

	private String hashPayload(Object requestPayload) {
		byte[] canonicalBytes = jsonMapper.writeValueAsBytes(requestPayload);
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
