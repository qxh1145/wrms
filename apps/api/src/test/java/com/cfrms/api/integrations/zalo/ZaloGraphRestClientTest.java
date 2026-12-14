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
	void mapsGraphErrorCodesAnd4xxToInvalidTokenAndServerErrorsOrTimeoutsToUnavailable() throws Exception {
		AtomicReference<String> mode = new AtomicReference<>("error-452");
		String baseUrl = startServer(exchange -> {
			switch (mode.get()) {
				case "error-452" -> writeJson(exchange, 200, "{\"error\":452,\"message\":\"Session key invalid\"}");
				case "http-401" -> writeJson(exchange, 401, "{\"error\":-1,\"message\":\"Unauthorized\"}");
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

		mode.set("http-401");
		assertThat(client.fetchUserId("bad-token")).isInstanceOf(ZaloIdentityResult.InvalidToken.class);

		mode.set("http-503");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);

		mode.set("timeout");
		assertThat(client.fetchUserId("any-token")).isInstanceOf(ZaloIdentityResult.Unavailable.class);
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
