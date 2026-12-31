package com.cfrms.api.core.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.settings.DeploymentConfigProperties;

class SignedFileUrlServiceTest {

	private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");

	private final SignedFileUrlService service = new SignedFileUrlService(
		new DeploymentConfigProperties("https://example.com", "abc123", "unit-test-hmac-secret", "ZALO"),
		Clock.fixed(NOW, ZoneOffset.UTC)
	);

	@Test
	void signsAndVerifiesRelativeUrlAndRejectsTamperingOrExpiry() {
		UUID imageId = UUID.randomUUID();
		String path = service.createSignedPath(imageId, false, Duration.ofSeconds(300));

		assertThat(path).startsWith("/api/v1/files/" + imageId + "?expires=");
		long expires = extractLongParam(path, "expires");
		String sig = extractStringParam(path, "sig");

		assertThat(service.verify(imageId, expires, false, sig)).isTrue();
		assertThat(service.verify(UUID.randomUUID(), expires, false, sig)).isFalse();
		assertThat(service.verify(imageId, expires + 1, false, sig)).isFalse();
		assertThat(service.verify(imageId, expires, true, sig)).isFalse();
		assertThat(service.verify(imageId, expires, false, "deadbeef")).isFalse();
		assertThat(service.verify(imageId, expires, false, "not-hex!")).isFalse();
		assertThat(service.verify(imageId, NOW.minusSeconds(1).getEpochSecond(), false, sig)).isFalse();
	}

	private static long extractLongParam(String path, String name) {
		return Long.parseLong(extractStringParam(path, name));
	}

	private static String extractStringParam(String path, String name) {
		String query = path.substring(path.indexOf('?') + 1);
		for (String part : query.split("&")) {
			String[] kv = part.split("=", 2);
			if (kv[0].equals(name)) {
				return kv[1];
			}
		}
		throw new IllegalArgumentException("Missing param " + name);
	}
}
