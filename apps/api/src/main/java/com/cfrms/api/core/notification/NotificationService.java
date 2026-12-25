package com.cfrms.api.core.notification;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Sole writer for {@code notification} and {@code device_token} (Story 0.11 / AD-10, AD-27 rule 1).
 * Every write method requires an active transaction ({@link Propagation#MANDATORY}).
 */
@Service
public class NotificationService {

	private static final Object TX_DEDUP_KEY = new Object();
	private static final Duration DEFAULT_PUSH_MAX_AGE = Duration.ofHours(24);
	private static final Duration MAX_PUSH_BACKOFF = Duration.ofHours(1);

	private final NotificationRepository notificationRepository;
	private final DeviceTokenRepository deviceTokenRepository;
	private final JdbcClient jdbcClient;
	private final NotificationParamsCodec paramsCodec;
	private final Clock clock;

	NotificationService(
		NotificationRepository notificationRepository,
		DeviceTokenRepository deviceTokenRepository,
		JdbcClient jdbcClient,
		NotificationParamsCodec paramsCodec,
		Clock clock
	) {
		this.notificationRepository = notificationRepository;
		this.deviceTokenRepository = deviceTokenRepository;
		this.jdbcClient = jdbcClient;
		this.paramsCodec = paramsCodec;
		this.clock = clock;
	}

	/**
	 * Enqueues or updates a structured notification row inside the caller's transaction.
	 * Enforces at most one row per {@code (recipientId, type)} within a single command transaction
	 * so multi-step transitions carry the final state without emitting duplicate notifications
	 * (AD-10 rule 1).
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public UUID enqueue(UUID recipientId, UUID objectId, NotificationParams params) {
		Objects.requireNonNull(recipientId, "recipientId");
		Objects.requireNonNull(objectId, "objectId");
		Objects.requireNonNull(params, "params");
		params.targetObjectId().ifPresent(targetId -> {
			if (!targetId.equals(objectId)) {
				throw new IllegalArgumentException(
					"objectId " + objectId + " does not match params targetObjectId " + targetId
				);
			}
		});

		String paramsJson = paramsCodec.serialize(params);
		DedupKey key = new DedupKey(recipientId, params.type());
		Map<DedupKey, NotificationEntity> txMap = currentTransactionDedupMap();

		NotificationEntity existing = txMap != null ? txMap.get(key) : null;
		if (existing != null) {
			existing.updatePayload(objectId, paramsJson);
			notificationRepository.save(existing);
			return existing.getId();
		}

		UUID id = UUID.randomUUID();
		NotificationEntity created = new NotificationEntity(
			id,
			recipientId,
			params.type(),
			objectId,
			paramsJson,
			Instant.now(clock)
		);
		NotificationEntity saved = notificationRepository.save(created);
		if (txMap != null) {
			txMap.put(key, saved);
		}
		return saved.getId();
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public List<PendingPushNotification> claimPendingPushBatch(int limit, Duration leaseDuration) {
		return claimPendingPushBatch(limit, leaseDuration, DEFAULT_PUSH_MAX_AGE);
	}

	/**
	 * Claims up to {@code limit} unpushed, non-abandoned notifications younger than {@code maxAge}
	 * whose retry backoff has elapsed and whose recipient has at least one registered
	 * {@code device_token}, marking a microsecond-aligned claim lease so external FCM calls
	 * execute outside any database transaction (AD-10 rule 4, AD-13 rule 6).
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public List<PendingPushNotification> claimPendingPushBatch(
		int limit,
		Duration leaseDuration,
		Duration maxAge
	) {
		if (limit <= 0) {
			return List.of();
		}
		Objects.requireNonNull(leaseDuration, "leaseDuration");
		Objects.requireNonNull(maxAge, "maxAge");

		Instant now = Instant.now(clock).truncatedTo(ChronoUnit.MICROS);
		Instant leaseUntil = now.plus(leaseDuration).truncatedTo(ChronoUnit.MICROS);
		Instant minCreatedAt = now.minus(maxAge);

		List<UUID> candidateIds = jdbcClient.sql("""
			SELECT n.id
			FROM notification n
			WHERE n.pushed_at IS NULL
			  AND n.push_abandoned_at IS NULL
			  AND n.created_at >= :minCreatedAt
			  AND (n.push_claimed_until IS NULL OR n.push_claimed_until <= :now)
			  AND (n.next_push_attempt_at IS NULL OR n.next_push_attempt_at <= :now)
			  AND EXISTS (
			      SELECT 1
			      FROM device_token dt
			      WHERE dt.user_id = n.recipient_id
			  )
			ORDER BY COALESCE(n.next_push_attempt_at, n.created_at) ASC, n.created_at ASC, n.id ASC
			LIMIT :limit
			FOR UPDATE OF n SKIP LOCKED
			""")
			.param("minCreatedAt", OffsetDateTime.ofInstant(minCreatedAt, ZoneOffset.UTC))
			.param("now", OffsetDateTime.ofInstant(now, ZoneOffset.UTC))
			.param("limit", limit)
			.query(UUID.class)
			.list();

		if (candidateIds.isEmpty()) {
			return List.of();
		}

		Map<UUID, NotificationEntity> byId = new HashMap<>();
		for (NotificationEntity entity : notificationRepository.findAllById(candidateIds)) {
			byId.put(entity.getId(), entity);
		}

		Map<UUID, List<String>> tokensByUser = new HashMap<>();
		List<NotificationEntity> claimedEntities = new ArrayList<>(candidateIds.size());
		List<PendingPushNotification> batch = new ArrayList<>(candidateIds.size());

		for (UUID id : candidateIds) {
			NotificationEntity entity = byId.get(id);
			if (entity == null || entity.getPushedAt() != null || entity.getPushAbandonedAt() != null) {
				continue;
			}
			List<String> tokens = tokensByUser.computeIfAbsent(
				entity.getRecipientId(),
				uid -> deviceTokenRepository.findAllByUserIdOrderByUpdatedAtDesc(uid).stream()
					.map(DeviceTokenEntity::getToken)
					.toList()
			);
			if (tokens.isEmpty()) {
				continue;
			}
			entity.claimPushUntil(leaseUntil);
			claimedEntities.add(entity);
			batch.add(new PendingPushNotification(
				entity.getId(),
				entity.getRecipientId(),
				entity.getType(),
				entity.getObjectId(),
				tokens,
				entity.getPushAttempts(),
				leaseUntil
			));
		}

		if (!claimedEntities.isEmpty()) {
			notificationRepository.saveAll(claimedEntities);
		}
		return List.copyOf(batch);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void markPushed(UUID notificationId, Instant pushedAt) {
		markPushedIfLeaseMatches(notificationId, pushedAt, null);
	}

	/**
	 * Marks {@code pushedAt} only if the notification is still unpushed and, when
	 * {@code expectedClaimedUntil} is provided, still holds that claim lease.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public boolean markPushedIfLeaseMatches(UUID notificationId, Instant pushedAt, Instant expectedClaimedUntil) {
		Objects.requireNonNull(notificationId, "notificationId");
		Objects.requireNonNull(pushedAt, "pushedAt");
		NotificationEntity entity = notificationRepository.findById(notificationId).orElse(null);
		if (entity == null || entity.getPushedAt() != null) {
			return false;
		}
		if (!leaseMatches(entity, expectedClaimedUntil)) {
			return false;
		}
		entity.markPushed(pushedAt);
		notificationRepository.save(entity);
		return true;
	}

	/**
	 * Schedules the next retry with capped exponential backoff or abandons push delivery once
	 * {@code maxAttempts} is reached, keeping the in-app notification row intact.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void recordPushRetryOrAbandon(
		UUID notificationId,
		Instant expectedClaimedUntil,
		int maxAttempts,
		Duration initialBackoff,
		Instant now
	) {
		Objects.requireNonNull(notificationId, "notificationId");
		Objects.requireNonNull(initialBackoff, "initialBackoff");
		Objects.requireNonNull(now, "now");
		NotificationEntity entity = notificationRepository.findById(notificationId).orElse(null);
		if (entity == null || entity.getPushedAt() != null || entity.getPushAbandonedAt() != null) {
			return;
		}
		if (!leaseMatches(entity, expectedClaimedUntil)) {
			return;
		}
		int effectiveMaxAttempts = Math.max(1, maxAttempts);
		int attemptAfterFailure = entity.getPushAttempts() + 1;
		if (attemptAfterFailure >= effectiveMaxAttempts) {
			entity.abandonPush(now);
		}
		else {
			long multiplier = 1L << Math.min(entity.getPushAttempts(), 10);
			Duration delay = initialBackoff.multipliedBy(multiplier);
			if (delay.compareTo(MAX_PUSH_BACKOFF) > 0) {
				delay = MAX_PUSH_BACKOFF;
			}
			entity.recordRetryablePushFailure(now.plus(delay));
		}
		notificationRepository.save(entity);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void abandonPush(UUID notificationId, Instant expectedClaimedUntil, Instant abandonedAt) {
		Objects.requireNonNull(notificationId, "notificationId");
		Objects.requireNonNull(abandonedAt, "abandonedAt");
		NotificationEntity entity = notificationRepository.findById(notificationId).orElse(null);
		if (entity == null || entity.getPushedAt() != null || entity.getPushAbandonedAt() != null) {
			return;
		}
		if (!leaseMatches(entity, expectedClaimedUntil)) {
			return;
		}
		entity.abandonPush(abandonedAt);
		notificationRepository.save(entity);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void releasePushClaim(UUID notificationId) {
		Objects.requireNonNull(notificationId, "notificationId");
		notificationRepository.findById(notificationId).ifPresent(entity -> {
			entity.clearPushClaim();
			notificationRepository.save(entity);
		});
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public UUID registerDeviceToken(UUID userId, String token) {
		Objects.requireNonNull(userId, "userId");
		if (token == null || token.isBlank()) {
			throw new IllegalArgumentException("token must not be blank");
		}
		String trimmed = token.trim();
		Instant now = Instant.now(clock);
		return deviceTokenRepository.findByToken(trimmed)
			.map(existing -> {
				existing.reassignTo(userId, now);
				deviceTokenRepository.save(existing);
				return existing.getId();
			})
			.orElseGet(() -> {
				DeviceTokenEntity created = new DeviceTokenEntity(
					UUID.randomUUID(),
					userId,
					trimmed,
					now,
					now
				);
				return deviceTokenRepository.save(created).getId();
			});
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void removeDeviceToken(String token) {
		if (token == null || token.isBlank()) {
			return;
		}
		deviceTokenRepository.deleteByToken(token.trim());
	}

	/**
	 * Deletes the device token only when the row still belongs to {@code userId}.
	 * No-op when the token is blank, missing, or already reassigned to another account
	 * (Story 1.6 logout).
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public boolean removeDeviceTokenIfOwned(UUID userId, String token) {
		Objects.requireNonNull(userId, "userId");
		if (token == null || token.isBlank()) {
			return false;
		}
		return deviceTokenRepository.deleteByTokenAndUserId(token.trim(), userId) > 0;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public long removeDeviceTokensForUser(UUID userId) {
		Objects.requireNonNull(userId, "userId");
		return deviceTokenRepository.deleteByUserId(userId);
	}

	private static boolean leaseMatches(NotificationEntity entity, Instant expectedClaimedUntil) {
		if (expectedClaimedUntil == null) {
			return true;
		}
		Instant actual = entity.getPushClaimedUntil();
		return actual != null
			&& actual.truncatedTo(ChronoUnit.MICROS).equals(expectedClaimedUntil.truncatedTo(ChronoUnit.MICROS));
	}

	@SuppressWarnings("unchecked")
	private static Map<DedupKey, NotificationEntity> currentTransactionDedupMap() {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			return null;
		}
		Object existing = TransactionSynchronizationManager.getResource(TX_DEDUP_KEY);
		if (existing instanceof Map<?, ?> map) {
			return (Map<DedupKey, NotificationEntity>) map;
		}
		Map<DedupKey, NotificationEntity> created = new HashMap<>();
		TransactionSynchronizationManager.bindResource(TX_DEDUP_KEY, created);
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				TransactionSynchronizationManager.unbindResourceIfPossible(TX_DEDUP_KEY);
			}
		});
		return created;
	}

	private record DedupKey(UUID recipientId, NotificationType type) {
	}
}
