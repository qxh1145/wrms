package com.cfrms.api.core.http;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Timeouts for every outbound HTTP client. Distinct from PostgreSQL {@code lock_timeout}
 * and Hikari pool acquisition timeout.
 *
 * @param connectTimeout time allowed to establish a TCP connection
 * @param readTimeout time allowed to wait for a response body
 */
@ConfigurationProperties(prefix = "cfrms.http")
public record OutboundHttpProperties(Duration connectTimeout, Duration readTimeout) {

	public static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(5);

	public static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(10);

	public OutboundHttpProperties {
		if (connectTimeout == null) {
			connectTimeout = DEFAULT_CONNECT_TIMEOUT;
		}
		if (readTimeout == null) {
			readTimeout = DEFAULT_READ_TIMEOUT;
		}
		requirePositiveFinite("cfrms.http.connect-timeout", connectTimeout);
		requirePositiveFinite("cfrms.http.read-timeout", readTimeout);
	}

	private static void requirePositiveFinite(String name, Duration duration) {
		if (duration.isNegative() || duration.isZero()) {
			throw new IllegalArgumentException(name + " must be a positive finite duration");
		}
		long millis;
		try {
			millis = duration.toMillis();
		}
		catch (ArithmeticException ex) {
			throw new IllegalArgumentException(name + " must be a positive finite duration", ex);
		}
		if (millis <= 0) {
			throw new IllegalArgumentException(name + " must be a positive finite duration");
		}
	}
}
