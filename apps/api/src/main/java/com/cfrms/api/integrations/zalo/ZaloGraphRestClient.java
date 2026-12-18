package com.cfrms.api.integrations.zalo;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.Set;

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
	/**
	 * Documented Zalo token-rejection codes:
	 * 452 ("Session key invalid", observed in Story 0.1 spike S0/S4),
	 * -216 ("Access token is invalid", Zalo Open API docs),
	 * -124 ("Access token is invalid" in Zalo Open API ecosystem).
	 */
	private static final Set<Integer> INVALID_TOKEN_GRAPH_ERROR_CODES = Set.of(452, -216, -124);
	/**
	 * Documented Zalo transient/system/quota error codes (developers.zalo.me):
	 * -1 / -500 / 500 (system errors), -32 (rate limit),
	 * -211 / 12002 / 12003 / 12004 / 12010 (app/user quota), 2004 (temporarily disabled).
	 */
	private static final Set<Integer> TRANSIENT_GRAPH_ERROR_CODES = Set.of(
		-1, -32, -211, -500, 500, 2004, 12002, 12003, 12004, 12010
	);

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
		if (status.is5xxServerError() || status.value() == 408 || status.value() == 429) {
			log.warn("Zalo Graph /v2.0/me returned transient status {}", status.value());
			return new ZaloIdentityResult.Unavailable();
		}
		if (status.value() == 401 || status.value() == 403) {
			log.info("Zalo Graph /v2.0/me rejected token with status {}", status.value());
			return new ZaloIdentityResult.InvalidToken();
		}
		if (status.is4xxClientError()) {
			log.warn("Zalo Graph /v2.0/me returned non-auth 4xx status {}", status.value());
			return new ZaloIdentityResult.Unavailable();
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
			if (INVALID_TOKEN_GRAPH_ERROR_CODES.contains(payload.error())) {
				log.info("Zalo Graph /v2.0/me rejected token with error code {}", payload.error());
				return new ZaloIdentityResult.InvalidToken();
			}
			if (TRANSIENT_GRAPH_ERROR_CODES.contains(payload.error())) {
				log.warn("Zalo Graph /v2.0/me returned transient/quota error code {}", payload.error());
				return new ZaloIdentityResult.Unavailable();
			}
			log.warn("Zalo Graph /v2.0/me returned unrecognized error code {}; treating as unavailable", payload.error());
			return new ZaloIdentityResult.Unavailable();
		}
		if (payload.id() == null || payload.id().isBlank()) {
			log.warn("Zalo Graph /v2.0/me succeeded without id field");
			return new ZaloIdentityResult.Unavailable();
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
