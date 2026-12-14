package com.cfrms.api.integrations.zalo;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.cfrms.api.core.http.OutboundRestClientFactory;

/**
 * HTTP client for Zalo Graph {@code GET /v2.0/me?fields=id} using
 * {@link OutboundRestClientFactory#lenientExternalBuilder()} and {@code appsecret_proof}
 * per Story 0.1 S0/S4 results. Never logs tokens, {@code appSecret}, or proofs.
 */
public class ZaloGraphRestClient implements ZaloGraphClient {

	private static final Logger log = LoggerFactory.getLogger(ZaloGraphRestClient.class);
	private static final String HMAC_ALGORITHM = "HmacSHA256";
	private static final HexFormat HEX = HexFormat.of();
	private static final String GRAPH_ME_PATH = "/v2.0/me?fields=id";

	private final RestClient restClient;
	private final ZaloProperties properties;

	ZaloGraphRestClient(OutboundRestClientFactory factory, ZaloProperties properties) {
		this.restClient = factory.lenientExternalBuilder()
			.baseUrl(properties.graphBaseUrl())
			.build();
		this.properties = properties;
	}

	@Override
	public ZaloIdentityResult fetchUserId(String accessToken) {
		if (accessToken == null || accessToken.isBlank()) {
			return new ZaloIdentityResult.InvalidToken();
		}
		if (properties.appSecret().isBlank()) {
			log.warn("Zalo App Secret (cfrms.zalo.app-secret / CFRMS_ZALO_APP_SECRET) is not configured.");
			return new ZaloIdentityResult.Unavailable();
		}

		String proof = computeAppSecretProof(accessToken, properties.appSecret());
		try {
			return restClient.get()
				.uri(GRAPH_ME_PATH)
				.header("access_token", accessToken)
				.header("appsecret_proof", proof)
				.exchange((request, response) -> mapResponse(response.getStatusCode(), response));
		}
		catch (RestClientException ex) {
			log.warn("Zalo Graph /v2.0/me request failed: {}", ex.getClass().getSimpleName());
			return new ZaloIdentityResult.Unavailable();
		}
	}

	private ZaloIdentityResult mapResponse(
		HttpStatusCode status,
		RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse response
	) {
		if (status.is5xxServerError()) {
			log.warn("Zalo Graph /v2.0/me returned server status {}", status.value());
			return new ZaloIdentityResult.Unavailable();
		}
		if (status.is4xxClientError()) {
			log.info("Zalo Graph /v2.0/me rejected token with status {}", status.value());
			return new ZaloIdentityResult.InvalidToken();
		}
		if (!status.is2xxSuccessful()) {
			log.warn("Zalo Graph /v2.0/me returned unexpected status {}", status.value());
			return new ZaloIdentityResult.Unavailable();
		}

		GraphMePayload payload;
		try {
			payload = response.bodyTo(GraphMePayload.class);
		}
		catch (RuntimeException ex) {
			log.warn("Zalo Graph /v2.0/me returned unreadable body: {}", ex.getClass().getSimpleName());
			return new ZaloIdentityResult.Unavailable();
		}

		if (payload == null) {
			log.warn("Zalo Graph /v2.0/me returned empty body");
			return new ZaloIdentityResult.Unavailable();
		}
		if (payload.error() != null && payload.error() != 0) {
			log.info("Zalo Graph /v2.0/me returned error code {}", payload.error());
			return new ZaloIdentityResult.InvalidToken();
		}
		if (payload.id() == null || payload.id().isBlank()) {
			return new ZaloIdentityResult.InvalidToken();
		}
		return new ZaloIdentityResult.Verified(payload.id().trim());
	}

	static String computeAppSecretProof(String accessToken, String appSecret) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
			byte[] signature = mac.doFinal(accessToken.getBytes(StandardCharsets.UTF_8));
			return HEX.formatHex(signature);
		}
		catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Failed to compute Zalo appsecret_proof", ex);
		}
	}

	private record GraphMePayload(Integer error, String id) {
	}
}
