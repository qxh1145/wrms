package com.cfrms.api.core.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for server-side sessions (AD-5, NFR-5).
 */
@ConfigurationProperties(prefix = "cfrms.auth")
public record AuthProperties(
		String cookieName,
		Duration webIdleTimeout,
		Duration webMaxLifetime,
		Duration miniAppSessionTtl,
		Duration mobileSessionTtl,
		Duration touchInterval) {

	public static final String DEFAULT_COOKIE_NAME = "cfrms_session";
	public static final Duration DEFAULT_WEB_IDLE_TIMEOUT = Duration.ofHours(8);
	public static final Duration DEFAULT_WEB_MAX_LIFETIME = Duration.ofHours(24);
	public static final Duration DEFAULT_MINI_APP_SESSION_TTL = Duration.ofDays(30);
	public static final Duration DEFAULT_MOBILE_SESSION_TTL = Duration.ofDays(30);
	public static final Duration DEFAULT_TOUCH_INTERVAL = Duration.ofMinutes(1);

	public AuthProperties {
		if (cookieName == null || cookieName.isBlank()) {
			cookieName = DEFAULT_COOKIE_NAME;
		}
		if (webIdleTimeout == null) {
			webIdleTimeout = DEFAULT_WEB_IDLE_TIMEOUT;
		}
		if (webMaxLifetime == null) {
			webMaxLifetime = DEFAULT_WEB_MAX_LIFETIME;
		}
		if (miniAppSessionTtl == null) {
			miniAppSessionTtl = DEFAULT_MINI_APP_SESSION_TTL;
		}
		if (mobileSessionTtl == null) {
			mobileSessionTtl = DEFAULT_MOBILE_SESSION_TTL;
		}
		if (touchInterval == null) {
			touchInterval = DEFAULT_TOUCH_INTERVAL;
		}
		requirePositive("cfrms.auth.web-idle-timeout", webIdleTimeout);
		requirePositive("cfrms.auth.web-max-lifetime", webMaxLifetime);
		if (webMaxLifetime.compareTo(webIdleTimeout) < 0) {
			throw new IllegalArgumentException(
				"cfrms.auth.web-max-lifetime must be >= cfrms.auth.web-idle-timeout"
			);
		}
		requirePositive("cfrms.auth.mini-app-session-ttl", miniAppSessionTtl);
		requirePositive("cfrms.auth.mobile-session-ttl", mobileSessionTtl);
		if (touchInterval.isNegative()) {
			throw new IllegalArgumentException("cfrms.auth.touch-interval must not be negative");
		}
	}

	public Duration ttlFor(ClientType clientType) {
		return switch (clientType) {
			case WEB -> webIdleTimeout;
			case MINI_APP -> miniAppSessionTtl;
			case MOBILE -> mobileSessionTtl;
		};
	}

	public Duration maxLifetimeFor(ClientType clientType) {
		return switch (clientType) {
			case WEB -> webMaxLifetime;
			case MINI_APP -> miniAppSessionTtl;
			case MOBILE -> mobileSessionTtl;
		};
	}

	private static void requirePositive(String name, Duration duration) {
		if (duration.isNegative() || duration.isZero()) {
			throw new IllegalArgumentException(name + " must be positive");
		}
	}
}
