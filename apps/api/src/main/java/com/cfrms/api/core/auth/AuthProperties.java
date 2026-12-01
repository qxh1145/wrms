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
		Duration miniAppSessionTtl,
		Duration mobileSessionTtl) {

	public static final String DEFAULT_COOKIE_NAME = "cfrms_session";
	public static final Duration DEFAULT_WEB_IDLE_TIMEOUT = Duration.ofHours(8);
	public static final Duration DEFAULT_MINI_APP_SESSION_TTL = Duration.ofDays(30);
	public static final Duration DEFAULT_MOBILE_SESSION_TTL = Duration.ofDays(30);

	public AuthProperties {
		if (cookieName == null || cookieName.isBlank()) {
			cookieName = DEFAULT_COOKIE_NAME;
		}
		if (webIdleTimeout == null) {
			webIdleTimeout = DEFAULT_WEB_IDLE_TIMEOUT;
		}
		if (miniAppSessionTtl == null) {
			miniAppSessionTtl = DEFAULT_MINI_APP_SESSION_TTL;
		}
		if (mobileSessionTtl == null) {
			mobileSessionTtl = DEFAULT_MOBILE_SESSION_TTL;
		}
		requirePositive("cfrms.auth.web-idle-timeout", webIdleTimeout);
		requirePositive("cfrms.auth.mini-app-session-ttl", miniAppSessionTtl);
		requirePositive("cfrms.auth.mobile-session-ttl", mobileSessionTtl);
	}

	public Duration ttlFor(ClientType clientType) {
		return switch (clientType) {
			case WEB -> webIdleTimeout;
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
