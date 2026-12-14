package com.cfrms.api.core.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

/**
 * Sole writer for server-side {@code session} rows (AD-5, AD-25 rule 2).
 */
@Service
public class SessionService {

	private static final int TOKEN_BYTE_LENGTH = 32;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final HexFormat HEX_FORMAT = HexFormat.of();

	private final SessionRepository sessionRepository;
	private final JdbcClient jdbcClient;
	private final AuthProperties properties;
	private final SettingsService settingsService;
	private final Clock clock;

	SessionService(
		SessionRepository sessionRepository,
		JdbcClient jdbcClient,
		AuthProperties properties,
		SettingsService settingsService,
		Clock clock
	) {
		this.sessionRepository = sessionRepository;
		this.jdbcClient = jdbcClient;
		this.properties = properties;
		this.settingsService = settingsService;
		this.clock = clock;
	}

	/**
	 * Verifies that {@code role} is allowed to authenticate from {@code actualClientType}.
	 */
	public void verifyPlatform(Role role, ClientType actualClientType) {
		ClientType expected = role.expectedClientType();
		if (expected != actualClientType) {
			throw new BusinessException(ApiErrorCode.WRONG_PLATFORM, expected.wrongPlatformMessage());
		}
	}

	/**
	 * Creates a server-side session for {@code userId} inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public CreatedSession createSession(UUID userId, Role role, ClientType actualClientType) {
		verifyPlatform(role, actualClientType);

		String rawToken = generateRawToken();
		String tokenHash = hashToken(rawToken);
		Instant now = Instant.now(clock);
		Duration ttl = actualClientType == ClientType.MINI_APP
			? Duration.ofDays(settingsService.getInt(SettingKey.MINI_APP_SESSION_TTL_DAYS))
			: properties.ttlFor(actualClientType);
		Duration maxLifetime = actualClientType == ClientType.MINI_APP
			? ttl
			: properties.maxLifetimeFor(actualClientType);
		Instant expiresAt = now.plus(ttl);
		Instant maxExpiresAt = now.plus(maxLifetime);

		SessionEntity entity = new SessionEntity(
			UUID.randomUUID(),
			userId,
			tokenHash,
			actualClientType,
			now,
			now,
			expiresAt,
			maxExpiresAt
		);
		sessionRepository.save(entity);
		return new CreatedSession(entity.getId(), rawToken, actualClientType, expiresAt);
	}

	/**
	 * Deletes all expired server-side sessions inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int purgeExpiredSessions() {
		return sessionRepository.deleteExpiredSessions(Instant.now(clock));
	}

	/**
	 * Deletes up to {@code limit} expired sessions inside the caller's active transaction (AD-13).
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int purgeExpiredSessions(int limit) {
		if (limit <= 0) {
			return 0;
		}
		return jdbcClient.sql("""
			DELETE FROM session
			WHERE id IN (
			    SELECT id
			    FROM session
			    WHERE expires_at <= :now OR max_expires_at <= :now
			    ORDER BY expires_at ASC, id ASC
			    LIMIT :limit
			)
			""")
			.param("now", OffsetDateTime.ofInstant(Instant.now(clock), ZoneOffset.UTC))
			.param("limit", limit)
			.update();
	}

	/**
	 * Deletes a single session inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void revokeSession(UUID sessionId) {
		sessionRepository.deleteById(sessionId);
	}

	/**
	 * Deletes all sessions belonging to {@code userId} inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void revokeAllForUser(UUID userId) {
		sessionRepository.deleteByUserId(userId);
	}

	/**
	 * Deletes every other session belonging to {@code userId}, keeping {@code keepSessionId}
	 * active inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public int revokeOtherSessions(UUID userId, UUID keepSessionId) {
		Objects.requireNonNull(userId, "userId");
		Objects.requireNonNull(keepSessionId, "keepSessionId");
		return sessionRepository.deleteOtherSessionsForUser(userId, keepSessionId);
	}

	/**
	 * Verifies inside the caller's active transaction that {@code sessionId} still exists.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void requireSessionExists(UUID sessionId) {
		Objects.requireNonNull(sessionId, "sessionId");
		if (!sessionRepository.existsById(sessionId)) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
	}

	/**
	 * Replaces the secret token of an existing session (same row, same expiry) using a column-only
	 * update that never overwrites concurrent sliding-expiry touches, and returns the new raw token.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public String rotateSessionToken(UUID sessionId) {
		Objects.requireNonNull(sessionId, "sessionId");
		String rawToken = generateRawToken();
		int updated = sessionRepository.updateTokenHash(sessionId, hashToken(rawToken));
		if (updated != 1) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return rawToken;
	}

	public ResponseCookie buildWebSessionCookie(String rawToken) {
		return ResponseCookie.from(properties.cookieName(), rawToken)
			.httpOnly(true)
			.secure(true)
			.sameSite("Strict")
			.path("/")
			.build();
	}

	public ResponseCookie buildClearedWebSessionCookie() {
		return ResponseCookie.from(properties.cookieName(), "")
			.httpOnly(true)
			.secure(true)
			.sameSite("Strict")
			.path("/")
			.maxAge(0)
			.build();
	}

	static String hashToken(String rawToken) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
			return HEX_FORMAT.formatHex(hashed);
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 unavailable", ex);
		}
	}

	private static String generateRawToken() {
		byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
		SECURE_RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}
}
