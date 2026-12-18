package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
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

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.GuardProbeControllers;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class ZaloLoginIT {

	private static final Object SERVER_LOCK = new Object();
	private static HttpServer stubServer;
	private static final AtomicReference<StubBehavior> STUB_BEHAVIOR = new AtomicReference<>(
		StubBehavior.valid("zalo-resident-1001")
	);
	private static final AtomicInteger GRAPH_CALL_COUNT = new AtomicInteger();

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

	@BeforeEach
	void resetState() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
		GRAPH_CALL_COUNT.set(0);
		STUB_BEHAVIOR.set(StubBehavior.valid("zalo-resident-1001"));
	}

	@Test
	void firstLoginCreatesUnregisteredResidentIssuesMiniAppSessionFromSettingsAndReusesOnRelogin()
		throws Exception {
		String originalTtlDays = settingsService.getString(SettingKey.MINI_APP_SESSION_TTL_DAYS);
		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '7' WHERE key = ?",
				SettingKey.MINI_APP_SESSION_TTL_DAYS.key()
			);

			MvcResult firstResult = mockMvc.perform(post("/api/v1/auth/zalo")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"accessToken\":\"valid-zalo-token-1\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.expiresAt").isNotEmpty())
				.andExpect(jsonPath("$.user.role").value("RESIDENT"))
				.andExpect(jsonPath("$.user.registeredAt").isEmpty())
				.andExpect(jsonPath("$.user.mustChangePassword").value(false))
				.andReturn();

			JsonNode firstBody = jsonMapper.readTree(firstResult.getResponse().getContentAsString());
			UUID userId = UUID.fromString(firstBody.path("user").path("id").asString());
			String token1 = firstBody.path("token").asString();

			Map<String, Object> userRow = jdbcTemplate.queryForMap(
				"""
				SELECT role, zalo_id, phone, phone_verified, registered_at
				FROM "user"
				WHERE id = ?
				""",
				userId
			);
			assertThat(userRow.get("role")).isEqualTo("RESIDENT");
			assertThat(userRow.get("zalo_id")).isEqualTo("zalo-resident-1001");
			assertThat(userRow.get("phone")).isNull();
			assertThat(userRow.get("phone_verified")).isEqualTo(false);
			assertThat(userRow.get("registered_at")).isNull();

			Integer credentialCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM credential WHERE user_id = ?",
				Integer.class,
				userId
			);
			assertThat(credentialCount).isZero();

			Map<String, Object> sessionRow = jdbcTemplate.queryForMap(
				"""
				SELECT client_type, created_at, expires_at, max_expires_at
				FROM session
				WHERE user_id = ?
				""",
				userId
			);
			assertThat(sessionRow.get("client_type")).isEqualTo("mini_app");
			Instant createdAt = ((Timestamp) sessionRow.get("created_at")).toInstant();
			Instant expiresAt = ((Timestamp) sessionRow.get("expires_at")).toInstant();
			Instant maxExpiresAt = ((Timestamp) sessionRow.get("max_expires_at")).toInstant();
			assertThat(Duration.between(createdAt, expiresAt)).isEqualTo(Duration.ofDays(7));
			assertThat(maxExpiresAt).isEqualTo(expiresAt);

			// Unregistered RESIDENT can browse Mini App routes and inspect /me.
			mockMvc.perform(get("/api/v1/me")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
					.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userId.toString()))
				.andExpect(jsonPath("$.role").value("RESIDENT"))
				.andExpect(jsonPath("$.registeredAt").isEmpty());

			mockMvc.perform(get("/api/v1/resident/__test-guard")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
					.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("RESIDENT"));

			// Silent re-login even while carrying a stale/expired Bearer header succeeds and reuses same user.
			MvcResult secondResult = mockMvc.perform(post("/api/v1/auth/zalo")
					.header(HttpHeaders.AUTHORIZATION, "Bearer expired-or-stale-token")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"accessToken\":\"valid-zalo-token-2\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.user.id").value(userId.toString()))
				.andReturn();

			JsonNode secondBody = jsonMapper.readTree(secondResult.getResponse().getContentAsString());
			assertThat(secondBody.path("token").asString()).isNotEqualTo(token1);

			Integer residentCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM \"user\" WHERE zalo_id = ?",
				Integer.class,
				"zalo-resident-1001"
			);
			assertThat(residentCount).isEqualTo(1);
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalTtlDays,
				SettingKey.MINI_APP_SESSION_TTL_DAYS.key()
			);
		}
	}

	@Test
	void concurrentFirstLoginsForSameZaloIdCreateSingleAccountAndBothSucceed() throws Exception {
		STUB_BEHAVIOR.set(StubBehavior.valid("zalo-concurrent-user-42"));
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);

		Callable<MvcResult> task = () -> {
			ready.countDown();
			assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
			return mockMvc.perform(post("/api/v1/auth/zalo")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"accessToken\":\"concurrent-zalo-token\"}"))
				.andReturn();
		};

		ExecutorService executor = Executors.newFixedThreadPool(2);
		try {
			Future<MvcResult> firstFuture = executor.submit(task);
			Future<MvcResult> secondFuture = executor.submit(task);
			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();

			MvcResult first = firstFuture.get(10, TimeUnit.SECONDS);
			MvcResult second = secondFuture.get(10, TimeUnit.SECONDS);

			assertThat(first.getResponse().getStatus()).isEqualTo(200);
			assertThat(second.getResponse().getStatus()).isEqualTo(200);

			JsonNode firstBody = jsonMapper.readTree(first.getResponse().getContentAsString());
			JsonNode secondBody = jsonMapper.readTree(second.getResponse().getContentAsString());
			String firstUserId = firstBody.path("user").path("id").asString();
			String secondUserId = secondBody.path("user").path("id").asString();

			assertThat(firstUserId).isEqualTo(secondUserId);
			assertThat(firstBody.path("token").asString()).isNotEqualTo(secondBody.path("token").asString());

			Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM \"user\" WHERE zalo_id = ?",
				Integer.class,
				"zalo-concurrent-user-42"
			);
			assertThat(count).isEqualTo(1);
		}
		finally {
			executor.shutdownNow();
		}
	}

	@Test
	void rejectsClientSuppliedIdOrZaloIdBeforeCallingGraph() throws Exception {
		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\",\"id\":\"spoofed-id\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\",\"zaloId\":\"spoofed-zalo-id\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

		assertThat(GRAPH_CALL_COUNT.get()).isZero();
	}

	@Test
	void returns401WithoutCreatingUserOrSessionWhenZaloTokenInvalid() throws Exception {
		STUB_BEHAVIOR.set(StubBehavior.invalidToken());

		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"expired-token\"}"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"user\"", Integer.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM session", Integer.class)).isZero();
	}

	@Test
	void returns503ZaloUnavailableWhenZaloGraphTimesOutOrFails() throws Exception {
		STUB_BEHAVIOR.set(StubBehavior.timeout(Duration.ofMillis(700)));

		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\"}"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.code").value("ZALO_UNAVAILABLE"));

		STUB_BEHAVIOR.set(StubBehavior.serverError());

		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\"}"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.code").value("ZALO_UNAVAILABLE"));

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"user\"", Integer.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM session", Integer.class)).isZero();
	}

	@Test
	void rejectsLockedResidentAccountWithAccountLocked() throws Exception {
		UUID userId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-locked-99");
		authProbeSupport.lockUser(userId, Instant.now());
		STUB_BEHAVIOR.set(StubBehavior.valid("zalo-locked-99"));

		mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\"}"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("ACCOUNT_LOCKED"));

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM session WHERE user_id = ?", Integer.class, userId))
			.isZero();
	}

	@Test
	void residentCannotLoginWithPasswordAndReceives403OnOtherRoleRoutes() throws Exception {
		STUB_BEHAVIOR.set(StubBehavior.valid("zalo-isolated-user"));

		MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/zalo")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accessToken\":\"valid-token\"}"))
			.andExpect(status().isOk())
			.andReturn();
		String residentToken = jsonMapper.readTree(loginResult.getResponse().getContentAsString())
			.path("token")
			.asString();

		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"zalo-isolated-user\",\"password\":\"any-password-123\"}"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		for (String forbiddenRoute : List.of(
			"/api/v1/officer/__test-guard",
			"/api/v1/admin/__test-guard",
			"/api/v1/assignee/__test-guard"
		)) {
			mockMvc.perform(get(forbiddenRoute)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentToken)
					.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		}
	}

	@Test
	void enforcesRateLimitPerClientIpBeforeCallingZaloGraph() throws Exception {
		String originalLimit = settingsService.getString(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE);
		STUB_BEHAVIOR.set(StubBehavior.valid("zalo-ratelimit-user"));
		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '2' WHERE key = ?",
				SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE.key()
			);

			for (int i = 0; i < 2; i++) {
				mockMvc.perform(post("/api/v1/auth/zalo")
						.with(req -> {
							req.setRemoteAddr("198.51.100.88");
							return req;
						})
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accessToken\":\"ratelimit-token-" + i + "\"}"))
					.andExpect(status().isOk());
			}

			mockMvc.perform(post("/api/v1/auth/zalo")
					.with(req -> {
						req.setRemoteAddr("198.51.100.88");
						return req;
					})
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"accessToken\":\"ratelimit-token-blocked\"}"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));

			assertThat(GRAPH_CALL_COUNT.get()).isEqualTo(2);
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

	private static void ensureStubServerStarted() {
		synchronized (SERVER_LOCK) {
			if (stubServer != null) {
				return;
			}
			try {
				stubServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
				stubServer.createContext("/v2.0/me", ZaloLoginIT::handleGraphMe);
				stubServer.setExecutor(Executors.newCachedThreadPool());
				stubServer.start();
			}
			catch (IOException ex) {
				throw new IllegalStateException("Failed to start Zalo stub server", ex);
			}
		}
	}

	private static void handleGraphMe(HttpExchange exchange) throws IOException {
		GRAPH_CALL_COUNT.incrementAndGet();
		StubBehavior behavior = STUB_BEHAVIOR.get();
		if (behavior.delay() != null) {
			try {
				Thread.sleep(behavior.delay().toMillis());
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
		}
		byte[] bytes = behavior.body().getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
		exchange.sendResponseHeaders(behavior.status(), bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}

	private record StubBehavior(int status, String body, Duration delay) {

		static StubBehavior valid(String zaloId) {
			return new StubBehavior(200, "{\"error\":0,\"message\":\"Success\",\"id\":\"" + zaloId + "\"}", null);
		}

		static StubBehavior invalidToken() {
			return new StubBehavior(200, "{\"error\":452,\"message\":\"Session key invalid\"}", null);
		}

		static StubBehavior serverError() {
			return new StubBehavior(503, "{\"error\":-1,\"message\":\"Service unavailable\"}", null);
		}

		static StubBehavior timeout(Duration delay) {
			return new StubBehavior(200, "{\"error\":0,\"id\":\"late\"}", delay);
		}
	}
}
