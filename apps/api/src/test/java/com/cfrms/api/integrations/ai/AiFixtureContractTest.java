package com.cfrms.api.integrations.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.http.OutboundRestClientFactory;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AiFixtureContractTest {

	@Autowired
	private OutboundRestClientFactory outboundRestClientFactory;

	@Autowired
	private AiProperties aiProperties;

	private final AtomicReference<String> healthResponse = new AtomicReference<>(
			"{\"status\":\"UP\",\"modelVersion\":null}");
	private HttpServer server;
	private String baseUrl;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		createFixtureContext("/analyze-request", "analyze-request.json");
		createFixtureContext("/analyze-request-extra-field", "analyze-request-extra-field.json");
		createFixtureContext("/analyze-request-missing-threshold", "analyze-request-missing-threshold.json");
		createFixtureContext("/analyze-response", "analyze-response.json");
		createFixtureContext("/analyze-response-extra-field", "analyze-response-extra-field.json");
		createFixtureContext("/analyze-response-nested-extra-field", "analyze-response-nested-extra-field.json");
		createFixtureContext("/analyze-response-missing-processing-time",
				"analyze-response-missing-processing-time.json");
		createFixtureContext("/analyze-response-missing-invalid", "analyze-response-missing-invalid.json");
		createFixtureContext("/analyze-response-missing-confidence", "analyze-response-missing-confidence.json");
		createFixtureContext("/analyze-response-missing-score", "analyze-response-missing-score.json");
		server.createContext("/health", exchange -> writeResponse(exchange, healthResponse.get()));
		server.createContext("/v1/analyze", exchange -> writeResponse(exchange, readFixture("analyze-response.json")));
		server.start();
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
	}

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void strictClientReadsFixturesAndAiRestClientUsesTheSameContractMapper() throws Exception {
		RestClient strictClient = strictClient();
		AiAnalyzeRequest request = strictClient.get().uri("/analyze-request").retrieve().body(AiAnalyzeRequest.class);
		AiAnalyzeResponse fixtureResponse = strictClient.get()
			.uri("/analyze-response")
			.retrieve()
			.body(AiAnalyzeResponse.class);
		AiRestClient aiRestClient = new AiRestClient(outboundRestClientFactory, new AiProperties(baseUrl));
		AiAnalyzeResponse response = aiRestClient.analyze(request);

		assertThat(request).isNotNull();
		assertThat(fixtureResponse).isNotNull();
		assertThat(fixtureResponse.report().targetGroups().getFirst().score()).isEqualTo(0.875);
		assertThat(response.report().targetGroups().getFirst().groupId())
			.hasToString("40000000-0000-4000-8000-000000000001");
		assertThat(response.images().getFirst().fingerprint().version()).isEqualTo("mock-1");
	}

	@Test
	void strictClientRejectsUnknownFieldsAtEveryContractLevel() {
		RestClient strictClient = strictClient();

		assertThatThrownBy(() -> strictClient.get()
				.uri("/analyze-request-extra-field")
				.retrieve()
				.body(AiAnalyzeRequest.class))
			.hasRootCauseInstanceOf(UnrecognizedPropertyException.class);
		assertThatThrownBy(() -> strictClient.get()
				.uri("/analyze-response-extra-field")
				.retrieve()
				.body(AiAnalyzeResponse.class))
			.hasRootCauseInstanceOf(UnrecognizedPropertyException.class);
		assertThatThrownBy(() -> strictClient.get()
				.uri("/analyze-response-nested-extra-field")
				.retrieve()
				.body(AiAnalyzeResponse.class))
			.hasRootCauseInstanceOf(UnrecognizedPropertyException.class);
	}

	@Test
	void strictClientRejectsMissingRequiredFieldsIncludingPrimitives() {
		RestClient strictClient = strictClient();

		assertMissingRequiredField(strictClient, "/analyze-request-missing-threshold", AiAnalyzeRequest.class);
		assertMissingRequiredField(strictClient, "/analyze-response-missing-processing-time", AiAnalyzeResponse.class);
		assertMissingRequiredField(strictClient, "/analyze-response-missing-invalid", AiAnalyzeResponse.class);
		assertMissingRequiredField(strictClient, "/analyze-response-missing-confidence", AiAnalyzeResponse.class);
		assertMissingRequiredField(strictClient, "/analyze-response-missing-score", AiAnalyzeResponse.class);
	}

	@Test
	void aiHealthClientReportsUpDownEmptyAndTransportFailure() {
		AiRestClient aiRestClient = new AiRestClient(outboundRestClientFactory, new AiProperties(baseUrl));

		assertThat(aiRestClient.isReachable()).isTrue();
		healthResponse.set("{\"status\":\"UP\",\"modelVersion\":\"yolov8n-0123456789ab\"}");
		assertThat(aiRestClient.isReachable()).isTrue();
		healthResponse.set("{\"status\":\"DOWN\",\"modelVersion\":null}");
		assertThat(aiRestClient.isReachable()).isFalse();
		healthResponse.set(null);
		assertThat(aiRestClient.isReachable()).isFalse();

		AiRestClient unreachableClient = new AiRestClient(outboundRestClientFactory,
				new AiProperties("http://127.0.0.1:1"));
		assertThat(unreachableClient.isReachable()).isFalse();
	}

	@Test
	void aiBaseUrlDefaultsToLocalHostOutsideCompose() {
		assertThat(aiProperties.baseUrl()).isEqualTo("http://localhost:8000");
	}

	private RestClient strictClient() {
		return outboundRestClientFactory.strictBuilder().baseUrl(baseUrl).build();
	}

	private <T> void assertMissingRequiredField(RestClient client, String path, Class<T> responseType) {
		assertThatThrownBy(() -> client.get().uri(path).retrieve().body(responseType))
			.hasRootCauseInstanceOf(MismatchedInputException.class);
	}

	private void createFixtureContext(String path, String fixtureName) throws IOException {
		String responseBody = readFixture(fixtureName);
		server.createContext(path, exchange -> writeResponse(exchange, responseBody));
	}

	private String readFixture(String name) throws IOException {
		Path fixture = Path.of("..", "..", "contracts", "ai-fixtures", name).normalize();
		return Files.readString(fixture);
	}

	private static void writeResponse(HttpExchange exchange, String body) throws IOException {
		if (body == null) {
			exchange.sendResponseHeaders(204, -1);
			exchange.close();
			return;
		}
		byte[] response = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(200, response.length);
		try (var output = exchange.getResponseBody()) {
			output.write(response);
		}
	}
}
