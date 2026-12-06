package com.cfrms.api.core.storage;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Private disk storage and upload rate-limit configuration (AD-14, AD-16 rule 4).
 */
@ConfigurationProperties(prefix = "cfrms.storage")
public record StorageProperties(
		Path rootDir,
		int rateLimitPerMinute) {

	public StorageProperties {
		if (rootDir == null) {
			rootDir = Path.of("./data/uploads");
		}
		if (rateLimitPerMinute <= 0) {
			rateLimitPerMinute = 20;
		}
	}
}
