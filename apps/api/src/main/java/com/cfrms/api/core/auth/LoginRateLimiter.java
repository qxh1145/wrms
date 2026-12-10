package com.cfrms.api.core.auth;

import java.time.Duration;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

/**
 * Per-IP token-bucket rate limiter for {@code POST /api/v1/auth/login} driven by
 * {@link SettingKey#LOGIN_RATE_LIMIT_PER_MINUTE} (AD-14 rule 3, AD-22 rule 1).
 */
@Component
public class LoginRateLimiter {

	private static final int MAX_TRACKED_IPS = 10_000;
	private static final long IDLE_EVICTION_NANOS = Duration.ofMinutes(2).toNanos();

	private final SettingsService settingsService;
	private final ConcurrentHashMap<String, BucketEntry> buckets = new ConcurrentHashMap<>();

	public LoginRateLimiter(SettingsService settingsService) {
		this.settingsService = settingsService;
	}

	public void consumeOrThrow(String clientIp) {
		String key = Objects.requireNonNull(clientIp, "clientIp");
		int limit = settingsService.getInt(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE);
		if (limit <= 0) {
			throw new IllegalStateException("Setting 'login_rate_limit_per_minute' must be positive, got: " + limit);
		}

		long nowNanos = System.nanoTime();
		if (buckets.size() >= MAX_TRACKED_IPS && !buckets.containsKey(key)) {
			evictIdleOrOldest(nowNanos);
		}

		BucketEntry entry = buckets.compute(key, (ignored, existing) -> {
			if (existing == null || existing.limit != limit) {
				return new BucketEntry(limit, newBucket(limit), nowNanos);
			}
			existing.lastSeenNanos = nowNanos;
			return existing;
		});

		if (!entry.bucket.tryConsume(1)) {
			throw new BusinessException(ApiErrorCode.TOO_MANY_REQUESTS, ApiErrorMessages.TOO_MANY_REQUESTS);
		}
	}

	public void clear() {
		buckets.clear();
	}

	private void evictIdleOrOldest(long nowNanos) {
		buckets.entrySet().removeIf(entry -> (nowNanos - entry.getValue().lastSeenNanos) >= IDLE_EVICTION_NANOS);
		if (buckets.size() < MAX_TRACKED_IPS) {
			return;
		}
		int toRemove = Math.max(1, buckets.size() - MAX_TRACKED_IPS + (MAX_TRACKED_IPS / 10));
		buckets.entrySet().stream()
			.sorted(Comparator.comparingLong(entry -> entry.getValue().lastSeenNanos))
			.limit(toRemove)
			.map(Map.Entry::getKey)
			.toList()
			.forEach(buckets::remove);
	}

	private static Bucket newBucket(int capacityPerMinute) {
		Bandwidth bandwidth = Bandwidth.builder()
			.capacity(capacityPerMinute)
			.refillGreedy(capacityPerMinute, Duration.ofMinutes(1))
			.build();
		return Bucket.builder().addLimit(bandwidth).build();
	}

	private static final class BucketEntry {
		private final int limit;
		private final Bucket bucket;
		private volatile long lastSeenNanos;

		private BucketEntry(int limit, Bucket bucket, long lastSeenNanos) {
			this.limit = limit;
			this.bucket = bucket;
			this.lastSeenNanos = lastSeenNanos;
		}
	}
}
