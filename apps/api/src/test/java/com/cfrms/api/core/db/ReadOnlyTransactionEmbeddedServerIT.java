package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.web.client.RestClient;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.error.ApiErrorMessages;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Embedded-server proof for AD-27 rule 5: security-chain-only filter registration and
 * real HTTP GET → PostgreSQL read-only enforcement (SQLSTATE 25006).
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	ReadOnlyProbeControllers.class,
	ReadOnlyProbeSupport.class,
	ReadOnlyTransactionEmbeddedServerIT.ProbeSecurityConfiguration.class
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/db/test/readonly_probe_schema.sql")
class ReadOnlyTransactionEmbeddedServerIT {

	@LocalServerPort
	private int port;

	@Autowired
	private ReadOnlyTransactionFilter readOnlyTransactionFilter;

	@Autowired
	private List<FilterRegistrationBean<?>> filterRegistrationBeans;

	@Autowired
	private List<SecurityFilterChain> securityFilterChains;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ReadOnlyProbeSupport support;

	@Autowired
	private JsonMapper jsonMapper;

	private RestClient client;

	@BeforeEach
	void setUp() {
		client = RestClient.builder()
			.baseUrl("http://127.0.0.1:" + port)
			.requestFactory(new JdkClientHttpRequestFactory())
			.defaultStatusHandler(status -> true, (request, response) -> {
				// Do not throw on 4xx/5xx; tests assert status explicitly.
			})
			.build();
		jdbcTemplate.update("DELETE FROM readonly_probe");
		support.clearCapturedSqlState();
	}

	@Test
	void readOnlyFilterIsNotActivelyRegisteredAsServletFilter() {
		FilterRegistrationBean<?> registration = filterRegistrationBeans.stream()
			.filter(bean -> bean.getFilter() == readOnlyTransactionFilter)
			.findFirst()
			.orElseThrow();
		assertThat(registration.isEnabled()).isFalse();
	}

	@Test
	void eachSecurityChainContainsReadOnlyFilterAtMostOnce() {
		assertThat(securityFilterChains)
			.isNotEmpty()
			.allSatisfy(chain -> assertThat(chain.getFilters().stream()
				.filter(ReadOnlyTransactionFilter.class::isInstance)
				.count()).isLessThanOrEqualTo(1L));
		assertThat(securityFilterChains.stream()
			.flatMap(chain -> chain.getFilters().stream())
			.filter(ReadOnlyTransactionFilter.class::isInstance)
			.count()).isGreaterThanOrEqualTo(1L);
	}

	@Test
	void httpGetRunsInsidePostgresReadOnlyTransaction() {
		ResponseEntity<String> response = client.get()
			.uri("/api/v1/__test/readonly/status")
			.accept(MediaType.APPLICATION_JSON)
			.retrieve()
			.toEntity(String.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		JsonNode json = jsonMapper.readTree(response.getBody());
		assertThat(json.path("filterActive").asBoolean()).isTrue();
		assertThat(json.path("transactionReadOnly").asString()).isEqualToIgnoringCase("on");
	}

	@Test
	void httpGetWriteIsRejectedWithSqlState25006AndApiError() {
		assertThat(support.countRows()).isZero();

		ResponseEntity<String> response = client.get()
			.uri("/api/v1/__test/readonly/write")
			.accept(MediaType.APPLICATION_JSON)
			.retrieve()
			.toEntity(String.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(response.getBody())
			.contains("INTERNAL_ERROR")
			.contains(ApiErrorMessages.INTERNAL_ERROR)
			.doesNotContain("INSERT")
			.doesNotContain("25006")
			.doesNotContain("\"trace\"");

		JsonNode json = jsonMapper.readTree(response.getBody());
		assertThat(json.path("code").asString()).isEqualTo("INTERNAL_ERROR");
		assertThat(json.path("message").asString()).isEqualTo(ApiErrorMessages.INTERNAL_ERROR);

		assertThat(support.lastCapturedSqlState()).isEqualTo("25006");
		assertThat(support.countRows()).isZero();
	}

	/**
	 * Narrow permit-all chain for probe paths so RestClient can call without Story 0.7 auth.
	 * Still registers the production {@link ReadOnlyTransactionFilter} once in this chain.
	 */
	@TestConfiguration(proxyBeanMethods = false)
	static class ProbeSecurityConfiguration {

		@Bean
		@Order(0)
		SecurityFilterChain readonlyProbeSecurityFilterChain(HttpSecurity http,
				ReadOnlyTransactionFilter readOnlyTransactionFilter) throws Exception {
			http.securityMatcher("/api/v1/__test/readonly/**")
				.csrf(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
				.addFilterAfter(readOnlyTransactionFilter, AuthorizationFilter.class);
			return http.build();
		}
	}
}
