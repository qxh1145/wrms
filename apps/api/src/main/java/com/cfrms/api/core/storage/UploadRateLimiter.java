package com.cfrms.api.core.storage;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

/**
 * Per-account token-bucket rate limiter for {@code POST /api/v1/uploads} (AD-14 rule 3).
 */
@Component
class UploadRateLimiter {

	private final int capacityPerMinute;
	private final ConcurrentHashMap<UUID, Bucket> buckets = new ConcurrentHashMap<>();

	UploadRateLimiter(StorageProperties properties) {
		this.capacityPerMinute = properties.rateLimitPerMinute();
	}

	void consumeOrThrow(UUID userId) {
		Bucket bucket = buckets.computeIfAbsent(userId, ignored -> newBucket());
		if (!bucket.tryConsume(1)) {
			throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
		}
	}

	private Bucket newBucket() {
		Bandwidth limit = Bandwidth.builder()
			.capacity(capacityPerMinute)
			.refillGreedy(capacityPerMinute, Duration.ofMinutes(1))
			.build();
		return Bucket.builder().addLimit(limit).build();
	}
}
