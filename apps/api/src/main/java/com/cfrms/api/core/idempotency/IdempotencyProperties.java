package com.cfrms.api.core.idempotency;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for {@code idempotency_key} TTL cleanup (AD-19).
 */
@ConfigurationProperties(prefix = "cfrms.idempotency")
public record IdempotencyProperties(Duration ttl) {

	public static final Duration DEFAULT_TTL = Duration.ofDays(7);

	public IdempotencyProperties {
		if (ttl == null) {
			ttl = DEFAULT_TTL;
		}
		if (ttl.isNegative() || ttl.isZero()) {
			throw new IllegalArgumentException("cfrms.idempotency.ttl must be positive");
		}
	}
}
