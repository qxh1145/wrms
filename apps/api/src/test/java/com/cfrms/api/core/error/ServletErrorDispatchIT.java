package com.cfrms.api.core.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.db.ReadOnlyTransactionFilter;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Embedded-server proof that {@code HttpServletResponse.sendError()} dispatches through
 * {@link ApiErrorController} with status and ApiError contract preserved.
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	ErrorProbeControllers.class,
	ServletErrorDispatchIT.ProbeSecurityConfiguration.class
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServletErrorDispatchIT {

	@LocalServerPort
	private int port;

	@Autowired
	private JsonMapper jsonMapper;

	private RestClient client;

	@BeforeEach
	void setUp() {
		client = RestClient.builder()
			.baseUrl("http://127.0.0.1:" + port)
			.requestFactory(new JdkClientHttpRequestFactory())
			.defaultStatusHandler(status -> true, (request, response) -> {
			})
			.build();
	}

	@Test
	void sendErrorDispatchesToApiErrorWithPreservedStatus() {
		ResponseEntity<String> response = client.get()
			.uri("/api/v1/__test/send-error/499")
			.accept(MediaType.APPLICATION_JSON)
			.retrieve()
			.toEntity(String.class);

		assertThat(response.getStatusCode().value()).isEqualTo(499);
		assertThat(response.getHeaders().getContentType()).isNotNull();
		assertThat(response.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_JSON)).isTrue();

		JsonNode json = jsonMapper.readTree(response.getBody());
		assertThat(json.path("code").asString()).isEqualTo("CLIENT_ERROR");
		assertThat(json.path("message").asString()).isEqualTo(ApiErrorMessages.CLIENT_ERROR);
		assertThat(json.get("fields") == null || json.get("fields").isNull()).isTrue();
		assertThat(response.getBody())
			.doesNotContain("timestamp")
			.doesNotContain("\"path\"")
			.doesNotContain("\"trace\"")
			.doesNotContain("sendError")
			.doesNotContain("stackTrace");
	}

	@Test
	void repeatedSendErrorDoesNotRecurseOrCorruptContract() {
		ResponseEntity<String> first = client.get()
			.uri("/api/v1/__test/send-error/499")
			.accept(MediaType.APPLICATION_JSON)
			.retrieve()
			.toEntity(String.class);
		ResponseEntity<String> second = client.get()
			.uri("/api/v1/__test/send-error/499")
			.accept(MediaType.APPLICATION_JSON)
			.retrieve()
			.toEntity(String.class);

		assertThat(first.getStatusCode().value()).isEqualTo(499);
		assertThat(second.getStatusCode().value()).isEqualTo(499);
		assertThat(second.getBody()).isEqualTo(first.getBody());
		assertThat(second.getStatusCode()).isNotEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class ProbeSecurityConfiguration {

		@Bean
		@Order(0)
		SecurityFilterChain errorProbeSecurityFilterChain(HttpSecurity http,
				ReadOnlyTransactionFilter readOnlyTransactionFilter) throws Exception {
			http.securityMatcher("/api/v1/__test/send-error/**")
				.csrf(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
				.addFilterAfter(readOnlyTransactionFilter, AuthorizationFilter.class);
			return http.build();
		}
	}
}
