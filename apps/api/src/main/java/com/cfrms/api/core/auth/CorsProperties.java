package com.cfrms.api.core.auth;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment-level CORS configuration (AD-16 rule 4, AD-22 rule 2).
 * Demo allows only {@code https://h5.zdn.vn} with credentials disabled.
 */
@ConfigurationProperties(prefix = "cfrms.cors")
public record CorsProperties(
		List<String> allowedOrigins,
		List<String> allowedHeaders,
		boolean allowCredentials) {

	public static final List<String> DEFAULT_ALLOWED_ORIGINS = List.of("https://h5.zdn.vn");
	public static final List<String> DEFAULT_ALLOWED_HEADERS = List.of(
		"Authorization",
		"Content-Type",
		"X-Client",
		"X-App-Version",
		"Idempotency-Key"
	);

	public CorsProperties {
		if (allowedOrigins == null) {
			allowedOrigins = DEFAULT_ALLOWED_ORIGINS;
		}
		else {
			boolean hadEntries = !allowedOrigins.isEmpty();
			allowedOrigins = allowedOrigins.stream()
				.filter(origin -> origin != null && !origin.isBlank())
				.map(String::trim)
				.toList();
			if (hadEntries && allowedOrigins.isEmpty()) {
				allowedOrigins = DEFAULT_ALLOWED_ORIGINS;
			}
		}
		if (allowedOrigins.contains("*")) {
			throw new IllegalArgumentException("cfrms.cors.allowed-origins must not contain wildcard '*'");
		}
		if (allowedHeaders == null) {
			allowedHeaders = DEFAULT_ALLOWED_HEADERS;
		}
		else {
			allowedHeaders = allowedHeaders.stream()
				.filter(header -> header != null && !header.isBlank())
				.map(String::trim)
				.toList();
			if (allowedHeaders.isEmpty()) {
				allowedHeaders = DEFAULT_ALLOWED_HEADERS;
			}
		}
		if (allowCredentials) {
			throw new IllegalArgumentException("cfrms.cors.allow-credentials must remain false (AD-22 rule 2)");
		}
	}
}
