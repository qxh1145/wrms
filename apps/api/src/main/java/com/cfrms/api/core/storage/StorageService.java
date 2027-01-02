package com.cfrms.api.core.storage;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.idempotency.IdempotencyHeaders;
import com.cfrms.api.core.idempotency.IdempotencyOutcome;
import com.cfrms.api.core.idempotency.IdempotencyService;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

/**
 * Single public facade for image uploads, ownership/expiry checks, signed download URLs,
 * and hidden/purge lifecycle hooks (Story 0.10 / AD-14, AD-15).
 */
@Service
public class StorageService {

	private static final ZoneId QUOTA_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
	static final String UPLOAD_COMMAND = "UPLOAD_IMAGE";
	private static final Logger log = LoggerFactory.getLogger(StorageService.class);

	private final ImageRepository imageRepository;
	private final ImageProcessor imageProcessor;
	private final LocalDiskBlobStore blobStore;
	private final SignedFileUrlService signedUrlService;
	private final UploadRateLimiter rateLimiter;
	private final SettingsService settingsService;
	private final IdempotencyService idempotencyService;
	private final JdbcClient jdbcClient;
	private final Clock clock;
	private final TransactionTemplate writeTx;

	StorageService(
			ImageRepository imageRepository,
			ImageProcessor imageProcessor,
			LocalDiskBlobStore blobStore,
			SignedFileUrlService signedUrlService,
			UploadRateLimiter rateLimiter,
			SettingsService settingsService,
			IdempotencyService idempotencyService,
			JdbcClient jdbcClient,
			Clock clock,
			PlatformTransactionManager transactionManager) {
		this.imageRepository = imageRepository;
		this.imageProcessor = imageProcessor;
		this.blobStore = blobStore;
		this.signedUrlService = signedUrlService;
		this.rateLimiter = rateLimiter;
		this.settingsService = settingsService;
		this.idempotencyService = idempotencyService;
		this.jdbcClient = jdbcClient;
		this.clock = clock;
		this.writeTx = new TransactionTemplate(transactionManager);
		this.writeTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		this.writeTx.setReadOnly(false);
	}

	public UploadResponse upload(
			AuthenticatedActor actor,
			MultipartFile file,
			ImageSource source,
			Instant capturedAt,
			Double lat,
			Double lng) {
		return upload(actor, file, source, capturedAt, lat, lng, null);
	}

	/**
	 * Uploads one image. When {@code idempotencyKey} is non-null, a retry with the same key and
	 * the same bytes/metadata returns the original {@code uploadId} without storing a new file or
	 * consuming rate limit/quota (AD-19).
	 */
	public UploadResponse upload(
			AuthenticatedActor actor,
			MultipartFile file,
			ImageSource source,
			Instant capturedAt,
			Double lat,
			Double lng,
			String idempotencyKey) {
		return upload(actor, file, source, capturedAt, lat, lng, idempotencyKey, null);
	}

	/**
	 * Uploads one image. When {@code idempotencyKey} is non-null, a retry with the same key and
	 * the same bytes/metadata returns the original {@code uploadId} without storing a new file or
	 * consuming rate limit/quota (AD-19). When {@code maxDimension} is non-null, images exceeding
	 * it on either side are downscaled to fit while preserving aspect ratio (never upscaled).
	 */
	public UploadResponse upload(
			AuthenticatedActor actor,
			MultipartFile file,
			ImageSource source,
			Instant capturedAt,
			Double lat,
			Double lng,
			String idempotencyKey,
			Integer maxDimension) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(source, "source");
		String validKey = idempotencyKey == null ? null : IdempotencyHeaders.requireValidKey(idempotencyKey);

		byte[] rawBytes;
		try {
			rawBytes = file != null ? file.getBytes() : new byte[0];
		}
		catch (IOException ex) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("file", "Không đọc được dữ liệu file ảnh."))
			);
		}

		Map<String, Object> idempotencyPayload = validKey == null
			? null
			: uploadIdempotencyPayload(rawBytes, source, capturedAt, lat, lng, maxDimension);
		if (validKey != null) {
			Optional<UUID> replayed = writeTx.execute(status ->
				idempotencyService.findReplay(actor.userId(), UPLOAD_COMMAND, validKey, idempotencyPayload));
			if (replayed != null && replayed.isPresent()) {
				return new UploadResponse(replayed.get());
			}
		}

		rateLimiter.consumeOrThrow(actor.userId());

		long maxUploadBytes = settingsService.getInt(SettingKey.MAX_UPLOAD_SIZE_MB) * 1024L * 1024L;
		long maxImagePixels = settingsService.getInt(SettingKey.MAX_IMAGE_PIXELS);
		long dailyLimitCount = settingsService.getInt(SettingKey.UPLOAD_DAILY_LIMIT);
		long dailyQuotaBytes = settingsService.getInt(SettingKey.UPLOAD_DAILY_QUOTA_MB) * 1024L * 1024L;

		Instant dayStart = clock.instant().atZone(QUOTA_ZONE).toLocalDate().atStartOfDay(QUOTA_ZONE).toInstant();
		long todayCount = imageRepository.countByUploaderIdAndReceivedAtGreaterThanEqual(actor.userId(), dayStart);
		if (todayCount >= dailyLimitCount) {
			throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
		}
		long todayBytes = imageRepository.sumSizeBytesByUploaderIdAndReceivedAtGreaterThanEqual(actor.userId(), dayStart);
		if (todayBytes >= dailyQuotaBytes) {
			throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
		}

		ImageProcessor.ProcessedImage processed = imageProcessor.process(
			rawBytes, maxUploadBytes, maxImagePixels, maxDimension
		);
		if (todayBytes + processed.bytes().length > dailyQuotaBytes) {
			throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
		}

		UUID imageId = UUID.randomUUID();
		String randomKey = UUID.randomUUID().toString();
		String storageKey = randomKey.substring(0, 2) + "/" + randomKey + "." + processed.extension();

		blobStore.write(storageKey, processed.bytes());
		UUID resultId;
		try {
			resultId = writeTx.execute(status -> {
				UUID claimId = null;
				if (validKey != null) {
					IdempotencyOutcome outcome =
						idempotencyService.claim(actor.userId(), UPLOAD_COMMAND, validKey, idempotencyPayload);
					if (outcome instanceof IdempotencyOutcome.Replayed(UUID existingId)) {
						return existingId;
					}
					claimId = ((IdempotencyOutcome.Claimed) outcome).claimId();
				}
				jdbcClient.sql("SELECT pg_advisory_xact_lock(hashtext(:lockKey))")
					.param("lockKey", "upload-quota:" + actor.userId())
					.query(Object.class)
					.single();
				long lockedCount = imageRepository.countByUploaderIdAndReceivedAtGreaterThanEqual(actor.userId(), dayStart);
				long lockedBytes = imageRepository.sumSizeBytesByUploaderIdAndReceivedAtGreaterThanEqual(actor.userId(), dayStart);
				if (lockedCount >= dailyLimitCount || lockedBytes + processed.bytes().length > dailyQuotaBytes) {
					throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
				}
				Instant receivedAt = clock.instant();
				ImageEntity entity = new ImageEntity(
					imageId,
					storageKey,
					actor.userId(),
					source,
					processed.contentType(),
					processed.bytes().length,
					processed.width(),
					processed.height(),
					capturedAt,
					lat,
					lng,
					receivedAt
				);
				imageRepository.save(entity);
				if (claimId != null) {
					idempotencyService.recordResourceId(claimId, imageId);
				}
				return imageId;
			});
		}
		catch (RuntimeException ex) {
			try {
				blobStore.deleteIfExists(storageKey);
			}
			catch (RuntimeException cleanupEx) {
				ex.addSuppressed(cleanupEx);
			}
			throw ex;
		}
		if (!imageId.equals(resultId)) {
			blobStore.deleteIfExists(storageKey);
		}
		return new UploadResponse(resultId);
	}

	private static Map<String, Object> uploadIdempotencyPayload(
			byte[] rawBytes,
			ImageSource source,
			Instant capturedAt,
			Double lat,
			Double lng,
			Integer maxDimension) {
		String fileSha256;
		try {
			fileSha256 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(rawBytes));
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 unavailable", ex);
		}
		Map<String, Object> payload = new TreeMap<>();
		payload.put("fileSha256", fileSha256);
		payload.put("source", source.name());
		payload.put("capturedAt", capturedAt == null ? null : capturedAt.toString());
		payload.put("lat", lat);
		payload.put("lng", lng);
		if (maxDimension != null) {
			payload.put("maxDimension", maxDimension);
		}
		return payload;
	}

	/**
	 * Verifies that {@code uploadId} exists, belongs to {@code callerId}, and has not been
	 * cleaned (Story 0.10 / AD-14 rule 2).
	 */
	public void requireOwnedActiveUpload(UUID uploadId, UUID callerId) {
		Objects.requireNonNull(uploadId, "uploadId");
		Objects.requireNonNull(callerId, "callerId");
		ImageEntity entity = imageRepository.findById(uploadId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		validateOwnedActiveUpload(entity, callerId);
	}

	/**
	 * Verifies under a pessimistic row lock that {@code uploadId} exists, belongs to
	 * {@code callerId}, and has not been cleaned. Callers must invoke this inside a
	 * transaction so the lock is held until commit, serializing with {@link #markCleaned}.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void requireOwnedActiveUploadForUpdate(UUID uploadId, UUID callerId) {
		Objects.requireNonNull(uploadId, "uploadId");
		Objects.requireNonNull(callerId, "callerId");
		ImageEntity entity = imageRepository.findByIdForUpdate(uploadId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		validateOwnedActiveUpload(entity, callerId);
	}

	private static void validateOwnedActiveUpload(ImageEntity entity, UUID callerId) {
		if (!entity.getUploaderId().equals(callerId)) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		if (entity.getCleanedAt() != null) {
			throw new BusinessException(ApiErrorCode.UPLOAD_EXPIRED, ApiErrorMessages.UPLOAD_EXPIRED);
		}
	}

	public String createSignedUrl(UUID imageId) {
		return createSignedUrl(imageId, false);
	}

	public String createRevealSignedUrl(UUID imageId) {
		return createSignedUrl(imageId, true);
	}

	private String createSignedUrl(UUID imageId, boolean reveal) {
		Objects.requireNonNull(imageId, "imageId");
		ImageEntity entity = imageRepository.findById(imageId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		if (entity.getCleanedAt() != null) {
			throw new BusinessException(ApiErrorCode.UPLOAD_EXPIRED, ApiErrorMessages.UPLOAD_EXPIRED);
		}
		if (entity.getHiddenAt() != null && !reveal) {
			throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
		}
		if (entity.getHiddenAt() != null && !reveal) {
			throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
		}
		int ttlSeconds = settingsService.getInt(
			reveal ? SettingKey.REVEAL_SIGNED_URL_TTL_SECONDS : SettingKey.SIGNED_URL_TTL_SECONDS
		);
		return signedUrlService.createSignedPath(imageId, reveal, Duration.ofSeconds(ttlSeconds));
	}

	DownloadableImage loadForDownload(UUID imageId, long expiresEpochSec, boolean reveal, String signature) {
		if (!signedUrlService.verify(imageId, expiresEpochSec, reveal, signature)) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		ImageEntity entity = imageRepository.findById(imageId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		if (entity.getCleanedAt() != null) {
			throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
		}
		if (entity.getHiddenAt() != null && !reveal) {
			throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
		}
		byte[] bytes = blobStore.read(entity.getStorageKey());
		if (bytes == null) {
			throw new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
		}
		return new DownloadableImage(bytes, entity.getContentType());
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void markHidden(UUID imageId, Instant hiddenAt, Instant purgeAfter) {
		Objects.requireNonNull(imageId, "imageId");
		Objects.requireNonNull(hiddenAt, "hiddenAt");
		Objects.requireNonNull(purgeAfter, "purgeAfter");
		ImageEntity entity = imageRepository.findById(imageId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		if (entity.getCleanedAt() != null) {
			throw new BusinessException(ApiErrorCode.UPLOAD_EXPIRED, ApiErrorMessages.UPLOAD_EXPIRED);
		}
		entity.markHidden(hiddenAt, purgeAfter);
	}

	/**
	 * Finds up to {@code limit} expired, unattached image IDs whose {@code received_at} is at or
	 * before {@code cutoff}. Excludes images referenced by {@code "user".avatar_image_id}
	 * (Story 1.7 / AD-14 rule 2).
	 */
	public List<UUID> findExpiredUnattachedUploadIds(Instant cutoff, int limit) {
		Objects.requireNonNull(cutoff, "cutoff");
		if (limit <= 0) {
			return List.of();
		}
		return jdbcClient.sql("""
			SELECT id
			FROM image
			WHERE cleaned_at IS NULL
			  AND received_at <= :cutoff
			  AND NOT EXISTS (
			      SELECT 1
			      FROM "user" u
			      WHERE u.avatar_image_id = image.id
			  )
			ORDER BY received_at ASC, id ASC
			LIMIT :limit
			""")
			.param("cutoff", OffsetDateTime.ofInstant(cutoff, ZoneOffset.UTC))
			.param("limit", limit)
			.query(UUID.class)
			.list();
	}

	/**
	 * Finds up to {@code limit} hidden/rejected image IDs whose {@code purge_after} deadline
	 * has elapsed at or before {@code cutoff} (AD-15 rule 5, rule 8).
	 */
	public List<UUID> findExpiredPurgeAfterImageIds(Instant cutoff, int limit) {
		Objects.requireNonNull(cutoff, "cutoff");
		if (limit <= 0) {
			return List.of();
		}
		return jdbcClient.sql("""
			SELECT id
			FROM image
			WHERE cleaned_at IS NULL
			  AND purge_after IS NOT NULL
			  AND purge_after <= :cutoff
			  AND NOT EXISTS (
			      SELECT 1
			      FROM "user" u
			      WHERE u.avatar_image_id = image.id
			  )
			ORDER BY purge_after ASC, id ASC
			LIMIT :limit
			""")
			.param("cutoff", OffsetDateTime.ofInstant(cutoff, ZoneOffset.UTC))
			.param("limit", limit)
			.query(UUID.class)
			.list();
	}

	/**
	 * Immediately marks an unattached image cleaned in its own transaction and deletes its
	 * blob after commit. Safe to call after a failed attach: skips if already cleaned or
	 * attached as an avatar (Story 1.7).
	 */
	public void markCleanedIfUnattached(UUID imageId) {
		Objects.requireNonNull(imageId, "imageId");
		writeTx.executeWithoutResult(status -> markCleaned(imageId, clock.instant()));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void markCleaned(UUID imageId, Instant cleanedAt) {
		Objects.requireNonNull(imageId, "imageId");
		Objects.requireNonNull(cleanedAt, "cleanedAt");
		ImageEntity entity = imageRepository.findByIdForUpdate(imageId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND));
		if (entity.getCleanedAt() != null) {
			return;
		}
		boolean attachedAsAvatar = Boolean.TRUE.equals(
			jdbcClient.sql("""
				SELECT EXISTS (
					SELECT 1
					FROM "user" u
					WHERE u.avatar_image_id = :imageId
				)
				""")
				.param("imageId", imageId)
				.query(Boolean.class)
				.single()
		);
		if (attachedAsAvatar) {
			log.debug("Skipping cleanup for imageId={} because it is attached as a user avatar", imageId);
			return;
		}
		String storageKey = entity.getStorageKey();
		entity.markCleaned(cleanedAt);
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					blobStore.deleteIfExists(storageKey);
				}
			});
		}
		else {
			blobStore.deleteIfExists(storageKey);
		}
	}

	record DownloadableImage(byte[] bytes, String contentType) {
	}
}
