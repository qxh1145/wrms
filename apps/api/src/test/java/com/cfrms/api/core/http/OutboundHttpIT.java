package com.cfrms.api.core.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;
import com.cfrms.api.core.error.ErrorProbeControllers;
import com.cfrms.api.core.json.JsonProbeControllers;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.exc.UnrecognizedPropertyException;

@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	TestProbeSecurityConfiguration.class,
	ErrorProbeControllers.class,
	JsonProbeControllers.class
})
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
	"cfrms.http.connect-timeout=2s",
	"cfrms.http.read-timeout=1s"
})
class OutboundHttpIT {

	@Autowired
	private OutboundHttpProperties properties;

	@Autowired
	private HttpClient outboundHttpClient;

	@Autowired
	private JdkClientHttpRequestFactory outboundClientHttpRequestFactory;

	@Autowired
	private OutboundRestClientFactory outboundRestClientFactory;

	@Autowired
	private MockMvc mockMvc;

	private HttpServer server;
	private final AtomicReference<String> lastRequestBody = new AtomicReference<>();

	@BeforeEach
	void startServer() throws IOException {
		lastRequestBody.set(null);
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/slow", exchange -> {
			try {
				Thread.sleep(3000);
				byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
				exchange.sendResponseHeaders(200, body.length);
				try (OutputStream os = exchange.getResponseBody()) {
					os.write(body);
				}
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				exchange.sendResponseHeaders(500, -1);
			}
		});
		server.createContext("/fast", exchange -> {
			byte[] body = "{\"value\":\"pong\"}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, body.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(body);
			}
		});
		server.createContext("/external-me", exchange -> {
			byte[] body = """
				{"id":"zalo-1","name":"Ada","undeclaredProviderField":"x","nested":{"extra":1}}
				""".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, body.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(body);
			}
		});
		server.createContext("/echo", exchange -> {
			byte[] requestBytes = exchange.getRequestBody().readAllBytes();
			lastRequestBody.set(new String(requestBytes, StandardCharsets.UTF_8));
			byte[] body = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, body.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(body);
			}
		});
		server.setExecutor(Executors.newCachedThreadPool());
		server.start();
	}

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void connectAndReadTimeoutsAreAppliedFromConfiguration() {
		assertThat(properties.connectTimeout()).isEqualTo(Duration.ofSeconds(2));
		assertThat(properties.readTimeout()).isEqualTo(Duration.ofSeconds(1));
		assertThat(outboundHttpClient.connectTimeout()).contains(Duration.ofSeconds(2));
		assertThat(outboundClientHttpRequestFactory).isNotNull();
		assertThat(properties.connectTimeout().toMillis()).isPositive();
		assertThat(properties.readTimeout().toMillis()).isPositive();
	}

	@Test
	void readTimeoutFailsAgainstSlowLocalServer() {
		String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		RestClient client = outboundRestClientFactory.strictBuilder().baseUrl(baseUrl).build();

		assertThatThrownBy(() -> client.get().uri("/slow").retrieve().toBodilessEntity())
			.isInstanceOf(ResourceAccessException.class);
	}

	@Test
	void strictClientCanCallFastLocalServer() {
		String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		RestClient client = outboundRestClientFactory.strictBuilder().baseUrl(baseUrl).build();

		FastResponse body = client.get().uri("/fast").retrieve().body(FastResponse.class);
		assertThat(body).isNotNull();
		assertThat(body.value()).isEqualTo("pong");
	}

	@Test
	void strictOutboundClientRejectsUnknownResponseFields() {
		String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		RestClient client = outboundRestClientFactory.strictBuilder().baseUrl(baseUrl).build();

		assertThatThrownBy(() -> client.get().uri("/external-me").retrieve().body(ExternalMeResponse.class))
			.hasRootCauseInstanceOf(UnrecognizedPropertyException.class);
	}

	@Test
	void lenientExternalClientAcceptsUnknownResponseFields() {
		String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		RestClient client = outboundRestClientFactory.lenientExternalBuilder().baseUrl(baseUrl).build();

		ExternalMeResponse body = client.get().uri("/external-me").retrieve().body(ExternalMeResponse.class);
		assertThat(body).isNotNull();
		assertThat(body.id()).isEqualTo("zalo-1");
		assertThat(body.name()).isEqualTo("Ada");
	}

	@Test
	void outboundRequestSerializationUsesCamelCaseAndInstantIso() {
		String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		Instant at = Instant.parse("2026-11-25T14:30:00Z");

		outboundRestClientFactory.strictBuilder().baseUrl(baseUrl).build()
			.post()
			.uri("/echo")
			.contentType(MediaType.APPLICATION_JSON)
			.body(new OutboundProbeRequest("Ada", at, ProbeStatus.IN_PROGRESS))
			.retrieve()
			.toBodilessEntity();

		assertThat(lastRequestBody.get())
			.contains("\"displayName\":\"Ada\"")
			.contains("\"occurredAt\":\"2026-11-25T14:30:00Z\"")
			.contains("\"status\":\"IN_PROGRESS\"")
			.doesNotContain("display_name")
			.doesNotContain("\"status\":0");

		lastRequestBody.set(null);
		outboundRestClientFactory.lenientExternalBuilder().baseUrl(baseUrl).build()
			.post()
			.uri("/echo")
			.contentType(MediaType.APPLICATION_JSON)
			.body(new OutboundProbeRequest("Bea", at, ProbeStatus.IN_PROGRESS))
			.retrieve()
			.toBodilessEntity();

		assertThat(lastRequestBody.get())
			.contains("\"displayName\":\"Bea\"")
			.contains("\"occurredAt\":\"2026-11-25T14:30:00Z\"")
			.contains("\"status\":\"IN_PROGRESS\"");
	}

	@Test
	void mvcMapperRemainsStrictDespiteLenientOutboundClient() throws Exception {
		outboundRestClientFactory.lenientExternalBuilder();

		mockMvc.perform(post("/api/v1/__test/json/echo")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"value\":\"x\",\"extra\":1}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

	record FastResponse(String value) {
	}

	record ExternalMeResponse(String id, String name) {
	}

	record OutboundProbeRequest(String displayName, Instant occurredAt, ProbeStatus status) {
	}

	enum ProbeStatus {
		IN_PROGRESS
	}
}
