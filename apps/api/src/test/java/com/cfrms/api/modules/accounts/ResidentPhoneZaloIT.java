package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import jakarta.servlet.http.Cookie;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class ResidentPhoneZaloIT {

	private static final String TEST_PHONE_GRAPH = "84900000199";
	private static final String TEST_PHONE_STORED = "0900000199";
	private static final String ACCESS_TOKEN = "resident-access-token";
	private static final String PHONE_TOKEN = "resident-phone-token";

	private static final Object SERVER_LOCK = new Object();
	private static HttpServer stubServer;
	private static final AtomicReference<String> SESSION_ZALO_ID = new AtomicReference<>("zalo-resident-phone-1");
	private static final AtomicReference<GraphStub> ME_STUB = new AtomicReference<>(GraphStub.meOk());
	private static final AtomicReference<GraphStub> INFO_STUB = new AtomicReference<>(GraphStub.infoOk(TEST_PHONE_GRAPH));
	private static final AtomicInteger ME_CALLS = new AtomicInteger();
	private static final AtomicInteger INFO_CALLS = new AtomicInteger();

	@DynamicPropertySource
	static void registerZaloStubProperties(DynamicPropertyRegistry registry) {
		ensureStubServerStarted();
		registry.add("cfrms.zalo.graph-base-url", () -> "http://127.0.0.1:" + stubServer.getAddress().getPort());
		registry.add("cfrms.zalo.app-secret", () -> "test-only-zalo-app-secret");
		registry.add("cfrms.http.read-timeout", () -> "400ms");
	}

	@AfterAll
	static void stopStubServer() {
		synchronized (SERVER_LOCK) {
			if (stubServer != null) {
				stubServer.stop(0);
				stubServer = null;
			}
		}
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private SettingsService settingsService;

	@Autowired
	private LoginRateLimiter loginRateLimiter;

	@Autowired
	private AuthProperties authProperties;

	@BeforeEach
	void resetState() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
		ME_CALLS.set(0);
		INFO_CALLS.set(0);
		SESSION_ZALO_ID.set("zalo-resident-phone-1");
		ME_STUB.set(GraphStub.meOk());
		INFO_STUB.set(GraphStub.infoOk(TEST_PHONE_GRAPH));
	}

	@Test
	void registersUnregisteredResidentFromZaloTokensAndPersistsNormalizedPhone() throws Exception {
		ResidentSession session = loginResident();

		MvcResult result = mockMvc.perform(phonePost(session.token(), zaloBody()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.phoneVerified").value(true))
			.andExpect(jsonPath("$.registeredAt").isNotEmpty())
			.andReturn();

		assertThat(jsonMapper.readTree(result.getResponse().getContentAsString()).path("phone").asString())
			.isEqualTo(TEST_PHONE_STORED);
		assertThat(INFO_CALLS.get()).isEqualTo(1);
		assertThat(ME_CALLS.get()).isEqualTo(1);

		Map<String, Object> row = jdbcTemplate.queryForMap(
			"SELECT phone, phone_verified, registered_at FROM \"user\" WHERE id = ?",
			session.userId()
		);
		assertThat(row.get("phone")).isEqualTo(TEST_PHONE_STORED);
		assertThat(row.get("phone_verified")).isEqualTo(true);
		assertThat(row.get("registered_at")).isNotNull();

		mockMvc.perform(authenticatedGet("/api/v1/me", session.token()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("RESIDENT"))
			.andExpect(jsonPath("$.registeredAt").isNotEmpty())
			.andExpect(jsonPath("$.phone").doesNotExist());
	}

	@Test
	void rejectsRawPhoneAndMissingTokensWithoutCallingGraph() throws Exception {
		ResidentSession session = loginResident();

		mockMvc.perform(phonePost(session.token(), "{\"phone\":\"" + TEST_PHONE_STORED + "\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("phone"));

		mockMvc.perform(phonePost(session.token(), "{\"accessToken\":\"" + ACCESS_TOKEN + "\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

		mockMvc.perform(phonePost(session.token(), "{\"phoneToken\":\"" + PHONE_TOKEN + "\",\"zaloId\":\"x\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

		assertThat(ME_CALLS.get()).isZero();
		assertThat(INFO_CALLS.get()).isZero();
		assertUnregistered(session.userId());
	}

	@Test
	void rejectsAccessTokenForAnotherZaloAccountWithoutCallingPhoneGraph() throws Exception {
		ResidentSession session = loginResident();
		ME_STUB.set(GraphStub.me("zalo-someone-else"));

		mockMvc.perform(phonePost(session.token(), zaloBody()))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("ZALO_PHONE_TOKEN_INVALID"));

		assertThat(ME_CALLS.get()).isEqualTo(1);
		assertThat(INFO_CALLS.get()).isZero();
		assertUnregistered(session.userId());
	}

	@Test
	void mapsExpiredPhoneTokenAndGraphOutageWithoutRegistering() throws Exception {
		ResidentSession session = loginResident();
		INFO_STUB.set(GraphStub.infoError(114));

		mockMvc.perform(phonePost(session.token(), zaloBody()))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("ZALO_PHONE_TOKEN_INVALID"));
		assertUnregistered(session.userId());

		INFO_STUB.set(GraphStub.infoError(-1403));
		mockMvc.perform(phonePost(session.token(), zaloBody()))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.code").value("ZALO_UNAVAILABLE"));
		assertUnregistered(session.userId());
	}

	@Test
	void secondPostReturnsExistingRegistrationWithoutCallingGraph() throws Exception {
		ResidentSession session = loginResident();
		mockMvc.perform(phonePost(session.token(), zaloBody())).andExpect(status().isOk());
		ME_CALLS.set(0);
		INFO_CALLS.set(0);

		mockMvc.perform(phonePost(session.token(), zaloBody()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.phoneVerified").value(true));

		assertThat(ME_CALLS.get()).isZero();
		assertThat(INFO_CALLS.get()).isZero();
	}

	@Test
	void concurrentFirstRegistrationsConvergeOnOneRegisteredAt() throws Exception {
		ResidentSession session = loginResident();
		ExecutorService pool = Executors.newFixedThreadPool(2);
		CountDownLatch start = new CountDownLatch(1);
		try {
			Future<Integer> first = pool.submit(() -> postAfter(start, session.token()));
			Future<Integer> second = pool.submit(() -> postAfter(start, session.token()));
			start.countDown();
			assertThat(first.get(10, TimeUnit.SECONDS)).isEqualTo(200);
			assertThat(second.get(10, TimeUnit.SECONDS)).isEqualTo(200);
		}
		finally {
			pool.shutdownNow();
		}

		Integer registered = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM \"user\" WHERE id = ? AND registered_at IS NOT NULL",
			Integer.class,
			session.userId()
		);
		assertThat(registered).isEqualTo(1);
	}

	@Test
	void enforcesPerAccountRateLimitBeforeCallingGraph() throws Exception {
		ResidentSession session = loginResident();
		String originalLimit = settingsService.getString(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE);
		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '2' WHERE key = ?",
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);
			mockMvc.perform(phonePost(session.token(), "{\"phone\":\"" + TEST_PHONE_STORED + "\"}"))
				.andExpect(status().isBadRequest());
			mockMvc.perform(phonePost(session.token(), "{\"phone\":\"" + TEST_PHONE_STORED + "\"}"))
				.andExpect(status().isBadRequest());
			mockMvc.perform(phonePost(session.token(), "{\"phone\":\"" + TEST_PHONE_STORED + "\"}"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
			assertThat(ME_CALLS.get()).isZero();
			assertThat(INFO_CALLS.get()).isZero();
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalLimit,
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);
			loginRateLimiter.clear();
		}
	}

	@Test
	void rejectsUnauthenticatedAndNonResidentCallers() throws Exception {
		mockMvc.perform(post("/api/v1/resident/phone")
				.contentType(MediaType.APPLICATION_JSON)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue())
				.content(zaloBody()))
			.andExpect(status().isUnauthorized());

		for (Role role : new Role[] { Role.WARD_OFFICER, Role.WARD_LEADER, Role.ADMIN, Role.TASK_ASSIGNEE }) {
			UUID userId = authProbeSupport.insertUser(role);
			CreatedSession session = authProbeSupport.createSession(userId, role);
			var builder = post("/api/v1/resident/phone")
				.contentType(MediaType.APPLICATION_JSON)
				.content(zaloBody())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, role.expectedClientType().wireValue());
			if (role.expectedClientType() == ClientType.WEB) {
				builder.cookie(new Cookie(authProperties.cookieName(), session.rawToken()));
			}
			else {
				builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken());
				builder.header("X-App-Version", "0.1.0");
			}
			mockMvc.perform(builder).andExpect(status().isForbidden());
		}
		assertThat(ME_CALLS.get()).isZero();
		assertThat(INFO_CALLS.get()).isZero();
	}

	@Test
	void requestAndResponseToStringRedactSensitiveValues() {
		ResidentPhoneRequest request = new ResidentPhoneRequest(ACCESS_TOKEN, PHONE_TOKEN, TEST_PHONE_STORED);
		assertThat(request.toString()).doesNotContain(ACCESS_TOKEN).doesNotContain(PHONE_TOKEN).doesNotContain(TEST_PHONE_STORED);
		ResidentPhoneResponse response = new ResidentPhoneResponse(TEST_PHONE_STORED, true, Instant.parse("2026-12-31T00:00:00Z"));
		assertThat(response.toString()).doesNotContain(TEST_PHONE_STORED);
	}

	private int postAfter(CountDownLatch start, String token) throws Exception {
		start.await(5, TimeUnit.SECONDS);
		return mockMvc.perform(phonePost(token, zaloBody())).andReturn().getResponse().getStatus();
	}

	private ResidentSession loginResident() {
		UUID userId = authProbeSupport.insertUser(Role.RESIDENT, SESSION_ZALO_ID.get());
		CreatedSession session = authProbeSupport.createSession(userId, Role.RESIDENT);
		return new ResidentSession(userId, session.rawToken());
	}

	private MockHttpServletRequestBuilder phonePost(String token, String body) {
		return post("/api/v1/resident/phone")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private MockHttpServletRequestBuilder authenticatedGet(String path, String token) {
		return get(path)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue());
	}

	private static String zaloBody() {
		return "{\"accessToken\":\"" + ACCESS_TOKEN + "\",\"phoneToken\":\"" + PHONE_TOKEN + "\"}";
	}

	private void assertUnregistered(UUID userId) {
		assertThat(jdbcTemplate.queryForObject(
			"SELECT registered_at FROM \"user\" WHERE id = ?",
			Object.class,
			userId
		)).isNull();
	}

	private static void ensureStubServerStarted() {
		synchronized (SERVER_LOCK) {
			if (stubServer != null) {
				return;
			}
			try {
				stubServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
				stubServer.createContext("/v2.0/me/info", ResidentPhoneZaloIT::handleInfo);
				stubServer.createContext("/v2.0/me", ResidentPhoneZaloIT::handleMe);
				stubServer.setExecutor(Executors.newCachedThreadPool());
				stubServer.start();
			}
			catch (IOException ex) {
				throw new IllegalStateException("Failed to start Zalo stub server", ex);
			}
		}
	}

	private static void handleMe(HttpExchange exchange) throws IOException {
		ME_CALLS.incrementAndGet();
		write(exchange, ME_STUB.get());
	}

	private static void handleInfo(HttpExchange exchange) throws IOException {
		INFO_CALLS.incrementAndGet();
		write(exchange, INFO_STUB.get());
	}

	private static void write(HttpExchange exchange, GraphStub stub) throws IOException {
		byte[] bytes = stub.body().getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
		exchange.sendResponseHeaders(stub.status(), bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}

	private record ResidentSession(UUID userId, String token) {
	}

	private record GraphStub(int status, String body) {
		static GraphStub meOk() {
			return me(SESSION_ZALO_ID.get());
		}

		static GraphStub me(String zaloId) {
			return new GraphStub(200, "{\"error\":0,\"id\":\"" + zaloId + "\"}");
		}

		static GraphStub infoOk(String number) {
			return new GraphStub(200, "{\"error\":0,\"data\":{\"number\":\"" + number + "\"}}");
		}

		static GraphStub infoError(int error) {
			return new GraphStub(200, "{\"error\":" + error + ",\"message\":\"stub\"}");
		}
	}
}
