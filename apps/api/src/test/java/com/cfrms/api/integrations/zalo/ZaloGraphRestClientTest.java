package com.cfrms.api.integrations.zalo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import com.cfrms.api.core.http.OutboundRestClientFactory;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

class ZaloGraphRestClientTest {

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void sendsAccessTokenAndAppSecretProofHeadersAndParsesIdLeniently() throws Exception {
		AtomicReference<String> seenUri = new AtomicReference<>();
		AtomicReference<String> seenAccessToken = new AtomicReference<>();
		AtomicReference<String> seenProof = new AtomicReference<>();

		String baseUrl = startServer(exchange -> {
			seenUri.set(exchange.getRequestURI().toString());
			seenAccessToken.set(exchange.getRequestHeaders().getFirst("access_token"));
			seenProof.set(exchange.getRequestHeaders().getFirst("appsecret_proof"));
			writeJson(exchange, 200, "{\"error\":0,\"message\":\"Success\",\"id\":\"123456789\",\"is_sensitive\":false}");
		});

		ZaloProperties properties = new ZaloProperties(baseUrl + "/", "app-secret-abc");
		assertThat(properties.graphBaseUrl()).isEqualTo(baseUrl);
		assertThat(properties.toString()).doesNotContain("app-secret-abc").contains("[REDACTED]");

		ZaloGraphRestClient client = new ZaloGraphRestClient(createFactory(Duration.ofSeconds(2)), properties);
		ZaloIdentityResult result = client.fetchUserId("zalo-user-token-001");

		assertThat(result).isEqualTo(new ZaloIdentityResult.Verified("123456789"));
		assertThat(seenUri.get()).isEqualTo("/v2.0/me?fields=id");
		assertThat(seenAccessToken.get()).isEqualTo("zalo-user-token-001");
		assertThat(seenProof.get())
			.isEqualTo(ZaloGraphRestClient.computeAppSecretProof("zalo-user-token-001", "app-secret-abc"))
			.hasSize(64);
	}

	@Test
	void mapsGraphErrorCodesAndHttpStatusesBetweenInvalidTokenAndUnavailable() throws Exception {
		AtomicReference<String> mode = new AtomicReference<>("error-452");
		String baseUrl = startServer(exchange -> {
			switch (mode.get()) {
				case "error-452" -> writeJson(exchange, 200, "{\"error\":452,\"message\":\"Session key invalid\"}");
				case "error-minus-216" -> writeJson(exchange, 200, "{\"error\":-216,\"message\":\"Access token invalid\"}");
				case "error-minus-124" -> writeJson(exchange, 200, "{\"error\":-124,\"message\":\"Access token is invalid\"}");
				case "error-100" -> writeJson(exchange, 200, "{\"error\":100,\"message\":\"Invalid parameter\"}");
				case "error-unknown" -> writeJson(exchange, 200, "{\"error\":9999,\"message\":\"Unrecognized error\"}");
				case "error-quota" -> writeJson(exchange, 200, "{\"error\":-211,\"message\":\"Out of quota\"}");
				case "error-quota-daily" -> writeJson(exchange, 200, "{\"error\":12002,\"message\":\"Daily quota reached\"}");
				case "error-rate" -> writeJson(exchange, 200, "{\"error\":-32,\"message\":\"Your application reached limit call api\"}");
				case "error-system" -> writeJson(exchange, 200, "{\"error\":-500,\"message\":\"System error\"}");
				case "error-minus-1" -> writeJson(exchange, 200, "{\"error\":-1,\"message\":\"General error\"}");
				case "empty-id" -> writeJson(exchange, 200, "{\"error\":0,\"id\":\"\"}");
				case "http-401" -> writeJson(exchange, 401, "{\"error\":-1,\"message\":\"Unauthorized\"}");
				case "http-403" -> writeJson(exchange, 403, "{\"error\":-1,\"message\":\"Forbidden\"}");
				case "http-408" -> writeJson(exchange, 408, "{\"error\":-1,\"message\":\"Request timeout\"}");
				case "http-429" -> writeJson(exchange, 429, "{\"error\":-1,\"message\":\"Too many requests\"}");
				case "http-503" -> writeJson(exchange, 503, "{\"error\":-1,\"message\":\"Service unavailable\"}");
				case "timeout" -> {
					try {
						Thread.sleep(600);
					}
					catch (InterruptedException ex) {
						Thread.currentThread().interrupt();
					}
					writeJson(exchange, 200, "{\"error\":0,\"id\":\"late\"}");
				}
				default -> writeJson(exchange, 200, "{\"error\":0,\"id\":\"ok\"}");
			}
		});

		ZaloGraphRestClient client = new ZaloGraphRestClient(
			createFactory(Duration.ofMillis(250)),
			new ZaloProperties(baseUrl, "secret-xyz")
		);

		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("error-minus-216");
		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("error-minus-124");
		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("error-100");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-unknown");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-quota");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-quota-daily");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-rate");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-system");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("error-minus-1");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("empty-id");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("http-401");
		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("http-403");
		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("http-408");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("http-429");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("http-503");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("timeout");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);
	}

	@Test
	void fetchPhoneNumberSendsSpikeHeadersAndReturnsRawNumberWithoutNormalizing() throws Exception {
		AtomicReference<String> seenUri = new AtomicReference<>();
		AtomicReference<String> seenAccessToken = new AtomicReference<>();
		AtomicReference<String> seenCode = new AtomicReference<>();
		AtomicReference<String> seenSecret = new AtomicReference<>();

		String baseUrl = startServer(exchange -> {
			seenUri.set(exchange.getRequestURI().toString());
			seenAccessToken.set(exchange.getRequestHeaders().getFirst("access_token"));
			seenCode.set(exchange.getRequestHeaders().getFirst("code"));
			seenSecret.set(exchange.getRequestHeaders().getFirst("secret_key"));
			writeJson(exchange, 200, "{\"error\":0,\"message\":\"Success\",\"data\":{\"number\":\"84900000111\"}}");
		});

		ZaloGraphRestClient client = new ZaloGraphRestClient(
			createFactory(Duration.ofSeconds(2)),
			new ZaloProperties(baseUrl, "app-secret-abc")
		);
		ZaloPhoneResult result = client.fetchPhoneNumber("zalo-user-token-001", "phone-code-001");

		assertThat(result).isInstanceOf(ZaloPhoneResult.Verified.class);
		assertThat(((ZaloPhoneResult.Verified) result).rawNumber()).isEqualTo("84900000111");
		assertThat(result.toString()).doesNotContain("84900000111");
		assertThat(seenUri.get()).isEqualTo("/v2.0/me/info");
		assertThat(seenAccessToken.get()).isEqualTo("zalo-user-token-001");
		assertThat(seenCode.get()).isEqualTo("phone-code-001");
		assertThat(seenSecret.get()).isEqualTo("app-secret-abc");
	}

	@Test
	void fetchPhoneNumberMapsTokenAndTransientGraphErrors() throws Exception {
		AtomicReference<String> mode = new AtomicReference<>("error-114");
		String baseUrl = startServer(exchange -> {
			switch (mode.get()) {
				case "error-114" -> writeJson(exchange, 200, "{\"error\":114,\"message\":\"Code invalid\"}");
				case "error-452" -> writeJson(exchange, 200, "{\"error\":452,\"message\":\"Session key invalid\"}");
				case "error-minus-1403" -> writeJson(exchange, 200, "{\"error\":-1403,\"message\":\"API permission\"}");
				case "error-minus-203" -> writeJson(exchange, 200, "{\"error\":-203,\"message\":\"Rate limited\"}");
				case "missing-number" -> writeJson(exchange, 200, "{\"error\":0,\"data\":{}}");
				case "http-503" -> writeJson(exchange, 503, "{\"error\":-1}");
				default -> writeJson(exchange, 200, "{\"error\":0,\"data\":{\"number\":\"0900000111\"}}");
			}
		});
		ZaloGraphRestClient client = new ZaloGraphRestClient(
			createFactory(Duration.ofSeconds(2)),
			new ZaloProperties(baseUrl, "secret-xyz")
		);

		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.InvalidToken.class);
		mode.set("error-452");
		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.InvalidToken.class);
		mode.set("error-minus-1403");
		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.Unavailable.class);
		mode.set("error-minus-203");
		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.Unavailable.class);
		mode.set("missing-number");
		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.Unavailable.class);
		mode.set("http-503");
		assertThat(client.fetchPhoneNumber("access", "phone")).isInstanceOf(ZaloPhoneResult.Unavailable.class);
	}

	@Test
	void returnsUnavailableWhenAppSecretIsMissingAndInvalidWhenTokenIsBlank() {
		ZaloGraphRestClient client = new ZaloGraphRestClient(
			createFactory(Duration.ofSeconds(1)),
			new ZaloProperties("http://localhost:9999", "")
		);
		assertThat(client.fetchUserId("   ")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);
		assertThat(client.fetchUserId("some-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);
	}

	private static OutboundRestClientFactory createFactory(Duration readTimeout) {
		HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(readTimeout);
		JsonMapper strict = JsonMapper.builder().build();
		JsonMapper lenient = JsonMapper.builder()
			.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();
		return new OutboundRestClientFactory(requestFactory, strict, lenient);
	}

	private String startServer(com.sun.net.httpserver.HttpHandler handler) throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/", handler);
		server.start();
		return "http://127.0.0.1:" + server.getAddress().getPort();
	}

	private static void writeJson(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
		throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}
}
