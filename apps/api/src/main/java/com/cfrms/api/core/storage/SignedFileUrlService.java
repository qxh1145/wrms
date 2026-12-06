package com.cfrms.api.core.storage;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import com.cfrms.api.core.settings.DeploymentConfigProperties;

/**
 * Generates and verifies HMAC-SHA256 signed relative {@code /api/v1/files/:id} URLs
 * (Story 0.10 / AD-14 rule 5, rule 6).
 */
@Component
class SignedFileUrlService {

	private static final String HMAC_ALGORITHM = "HmacSHA256";
	private static final HexFormat HEX = HexFormat.of();

	private final byte[] secretKeyBytes;
	private final Clock clock;

	SignedFileUrlService(DeploymentConfigProperties deploymentConfigProperties, Clock clock) {
		this.clock = clock;
		String configured = deploymentConfigProperties.signingSecret();
		if (configured != null && !configured.isBlank()) {
			this.secretKeyBytes = configured.getBytes(StandardCharsets.UTF_8);
		}
		else {
			// Local profile only (DeploymentMetadataService enforces non-blank outside local).
			byte[] ephemeral = new byte[32];
			new SecureRandom().nextBytes(ephemeral);
			this.secretKeyBytes = ephemeral;
		}
	}

	String createSignedPath(UUID imageId, boolean reveal, Duration ttl) {
		long expiresEpochSec = clock.instant().plus(ttl).getEpochSecond();
		String signature = sign(imageId, expiresEpochSec, reveal);
		return "/api/v1/files/" + imageId
			+ "?expires=" + expiresEpochSec
			+ "&reveal=" + (reveal ? 1 : 0)
			+ "&sig=" + signature;
	}

	boolean verify(UUID imageId, long expiresEpochSec, boolean reveal, String providedSignatureHex) {
		if (imageId == null || providedSignatureHex == null || providedSignatureHex.isBlank()) {
			return false;
		}
		if (expiresEpochSec < clock.instant().getEpochSecond()) {
			return false;
		}
		byte[] providedBytes;
		try {
			providedBytes = HEX.parseHex(providedSignatureHex);
		}
		catch (IllegalArgumentException ex) {
			return false;
		}
		byte[] expectedBytes = computeHmac(payload(imageId, expiresEpochSec, reveal));
		return MessageDigest.isEqual(expectedBytes, providedBytes);
	}

	private String sign(UUID imageId, long expiresEpochSec, boolean reveal) {
		return HEX.formatHex(computeHmac(payload(imageId, expiresEpochSec, reveal)));
	}

	private static String payload(UUID imageId, long expiresEpochSec, boolean reveal) {
		return imageId + ":" + expiresEpochSec + ":" + (reveal ? "1" : "0");
	}

	private byte[] computeHmac(String payload) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secretKeyBytes, HMAC_ALGORITHM));
			return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
		}
		catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Failed to compute HMAC-SHA256 signature", ex);
		}
	}
}
