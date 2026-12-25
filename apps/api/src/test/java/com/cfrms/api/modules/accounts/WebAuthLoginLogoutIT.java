package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.test.web.servlet.MvcResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.error.ApiErrorMessages;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class WebAuthLoginLogoutIT {

	private static final String TEST_CREDENTIAL = "test-only-login-fixture";
	private static final String WRONG_CREDENTIAL = "test-only-wrong-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private LoginRateLimiter loginRateLimiter;

	@Autowired
	private JsonMapper jsonMapper;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
	}

	private String loginJson(String username, String credential) throws Exception {
		return jsonMapper.writeValueAsString(new LoginRequest(username, credential));
	}

	@Test
	void webRolesLoginSetSecureStrictCookieAndGetMeReturnsIdentity() throws Exception {
		List<Role> webRoles = List.of(Role.ADMIN, Role.WARD_OFFICER, Role.WARD_LEADER);
		for (int i = 0; i < webRoles.size(); i++) {
			Role role = webRoles.get(i);
			String username = "staff_" + role.name().toLowerCase() + "_" + i;
			String fullName = "Cán bộ " + role.name();
			UUID userId = authProbeSupport.insertStaffUser(role, username, fullName, TEST_CREDENTIAL, false);

			MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson(username, TEST_CREDENTIAL)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.user.id").value(userId.toString()))
				.andExpect(jsonPath("$.user.username").value(username))
				.andExpect(jsonPath("$.user.fullName").value(fullName))
				.andExpect(jsonPath("$.user.role").value(role.name()))
				.andExpect(jsonPath("$.user.mustChangePassword").value(false))
				.andExpect(jsonPath("$.user.unitId").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.user.position").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.user.yearOfBirth").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.user.phone").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.user.email").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.user.avatarUrl").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.token").doesNotExist())
				.andExpect(header().exists(HttpHeaders.SET_COOKIE))
				.andReturn();

			String setCookie = loginResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
			assertThat(setCookie)
				.contains(authProperties.cookieName() + "=")
				.contains("HttpOnly")
				.contains("Secure")
				.contains("SameSite=Strict");

			Cookie cookie = loginResult.getResponse().getCookie(authProperties.cookieName());
			assertThat(cookie).isNotNull();
			assertThat(authProbeSupport.countSessionsForUser(userId)).isEqualTo(1);

			mockMvc.perform(get("/api/v1/me").cookie(cookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userId.toString()))
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.fullName").value(fullName))
				.andExpect(jsonPath("$.role").value(role.name()))
				.andExpect(jsonPath("$.mustChangePassword").value(false));
		}

		// Case-insensitive + trimmed username login also succeeds and surfaces mustChangePassword=true.
		UUID bootstrapId = authProbeSupport.insertStaffUser(
			Role.ADMIN, "Bootstrap.Admin", "Admin Mới", TEST_CREDENTIAL, true
		);
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("  bootstrap.admin  ", TEST_CREDENTIAL)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.id").value(bootstrapId.toString()))
			.andExpect(jsonPath("$.user.mustChangePassword").value(true));
	}

	@Test
	void validatesLoginPayloadAndAllowsStaleCookieOnLoginRoute() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("   ", "")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields.length()").value(2));

		assertThat(new LoginRequest("officer", TEST_CREDENTIAL).toString())
			.doesNotContain(TEST_CREDENTIAL);

		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "stale.cookie.user", "Cán bộ Stale", TEST_CREDENTIAL, false
		);
		mockMvc.perform(post("/api/v1/auth/login")
				.cookie(new Cookie(authProperties.cookieName(), "stale-deleted-token"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("stale.cookie.user", TEST_CREDENTIAL)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.id").value(officerId.toString()));

		// Unauthenticated GET /me returns 401; idempotent POST /logout with X-Client returns 204 and clears cookie,
		// while POST /logout without X-Client is rejected with 403 and emits no Set-Cookie (logout CSRF guard).
		mockMvc.perform(get("/api/v1/me"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		mockMvc.perform(post("/api/v1/auth/logout"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
		MvcResult anonLogout = mockMvc.perform(post("/api/v1/auth/logout")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();
		assertThat(anonLogout.getResponse().getHeader(HttpHeaders.SET_COOKIE))
			.contains(authProperties.cookieName() + "=")
			.contains("Max-Age=0");
	}

	@Test
	void unknownUsernameAndWrongPasswordReturnIdentical401WithoutSessionAndPersistAtomicFailedAttempt() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "officer.alpha", "Cán bộ Alpha", TEST_CREDENTIAL, false
		);

		MvcResult unknownResult = mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("no-such-user", WRONG_CREDENTIAL)))
			.andExpect(status().isUnauthorized())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andReturn();

		MvcResult wrongPassResult = mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("officer.alpha", WRONG_CREDENTIAL)))
			.andExpect(status().isUnauthorized())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andReturn();

		JsonNode unknownBody = jsonMapper.readTree(unknownResult.getResponse().getContentAsString());
		JsonNode wrongPassBody = jsonMapper.readTree(wrongPassResult.getResponse().getContentAsString());
		assertThat(unknownBody.path("code").asString()).isEqualTo("UNAUTHENTICATED");
		assertThat(wrongPassBody.path("code").asString()).isEqualTo("UNAUTHENTICATED");
		assertThat(unknownBody.path("message").asString())
			.isEqualTo(wrongPassBody.path("message").asString())
			.isEqualTo(ApiErrorMessages.INVALID_CREDENTIALS);

		assertThat(authProbeSupport.countAllSessions()).isZero();
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(1);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();
	}

	@Test
	void locksFor15MinutesAfter5WrongPasswordsAndResetsCounterOnSuccessOrExpiry() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "lockout.user", "Cán bộ Khóa", TEST_CREDENTIAL, false
		);

		for (int attempt = 1; attempt <= 5; attempt++) {
			mockMvc.perform(post("/api/v1/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("lockout.user", WRONG_CREDENTIAL + "-" + attempt)))
				.andExpect(status().isUnauthorized());
		}

		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isAfter(Instant.now());

		// Both wrong password AND 6th wrong attempt during lockout return 429 LOGIN_LOCKED without incrementing counter past 5.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("lockout.user", WRONG_CREDENTIAL + "-6")))
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.code").value("LOGIN_LOCKED"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);

		// Even with the correct password during the 15-minute lockout, login returns 429 LOGIN_LOCKED.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("lockout.user", TEST_CREDENTIAL)))
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.code").value("LOGIN_LOCKED"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
		assertThat(authProbeSupport.countAllSessions()).isZero();

		// Immediately after 15 minutes expire, logging in with the right password succeeds and resets failed_attempts = 0.
		authProbeSupport.setLockedUntil(officerId, Instant.now().minus(1, ChronoUnit.SECONDS));
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("lockout.user", TEST_CREDENTIAL)))
			.andExpect(status().isOk());
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isZero();
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();

		// Re-lock and verify a post-expiry wrong password resets failure window to 1 (does not re-lock immediately).
		for (int attempt = 1; attempt <= 5; attempt++) {
			mockMvc.perform(post("/api/v1/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content(loginJson("lockout.user", WRONG_CREDENTIAL + "-relock-" + attempt)))
				.andExpect(status().isUnauthorized());
		}
		authProbeSupport.setLockedUntil(officerId, Instant.now().minus(1, ChronoUnit.SECONDS));
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("lockout.user", WRONG_CREDENTIAL + "-after-expiry")))
			.andExpect(status().isUnauthorized());
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(1);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();

		// Successful login resets failed_attempts to 0.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("lockout.user", TEST_CREDENTIAL)))
			.andExpect(status().isOk());
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isZero();
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();
		assertThat(authProbeSupport.countSessionsForUser(officerId)).isEqualTo(2);
	}

	@Test
	void adminLockedAccountWithCorrectPasswordReturnsAccountLockedAndCreatesNoSession() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "admin.locked", "Cán bộ Bị Khóa", TEST_CREDENTIAL, false
		);
		authProbeSupport.lockUser(officerId, Instant.now().minus(5, ChronoUnit.MINUTES));

		// Wrong password on an Admin-locked account returns 401 without revealing ACCOUNT_LOCKED.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("admin.locked", WRONG_CREDENTIAL)))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("admin.locked", TEST_CREDENTIAL)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("ACCOUNT_LOCKED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.ACCOUNT_LOCKED))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

		assertThat(authProbeSupport.countAllSessions()).isZero();
	}

	@Test
	void taskAssigneeLoginOnWebReturnsWrongPlatformAndCreatesNoSession() throws Exception {
		authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "assignee.user", "Cán bộ Xử Lý", TEST_CREDENTIAL, false
		);

		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("assignee.user", TEST_CREDENTIAL)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.MOBILE.wrongPlatformMessage()))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

		assertThat(authProbeSupport.countAllSessions()).isZero();
	}

	@Test
	void idleWebSessionFor8HoursReturns401OnNextRequest() throws Exception {
		UUID leaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "leader.idle", "Lãnh đạo Phường", TEST_CREDENTIAL, false
		);
		CreatedSession session = authProbeSupport.createSession(leaderId, Role.WARD_LEADER);
		authProbeSupport.setSessionExpiresAt(session.sessionId(), Instant.now().minus(1, ChronoUnit.SECONDS));

		mockMvc.perform(get("/api/v1/me")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	@Test
	void getMeUpdatesLastActiveAtAndExtendsSlidingExpiryOutsideReadOnlyGetTransaction() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "touch.user", "Cán bộ Touch", TEST_CREDENTIAL, false
		);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Instant oldActive = Instant.now().minus(10, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.MILLIS);
		Instant oldExpiry = Instant.now().plus(2, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MILLIS);
		authProbeSupport.setSessionLastActiveAt(session.sessionId(), oldActive);
		authProbeSupport.setSessionExpiresAt(session.sessionId(), oldExpiry);

		mockMvc.perform(get("/api/v1/me")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value("touch.user"));

		assertThat(authProbeSupport.getSessionLastActiveAt(session.sessionId())).isAfter(oldActive);
		assertThat(authProbeSupport.getSessionExpiresAt(session.sessionId())).isAfter(oldExpiry);
	}

	@Test
	void logoutDeletesSessionAndClearsCookieSoOldCookieReturns401() throws Exception {
		UUID adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN, "logout.admin", "Admin Logout", TEST_CREDENTIAL, false
		);
		CreatedSession session = authProbeSupport.createSession(adminId, Role.ADMIN);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());

		// Missing X-Client header or mismatched X-Client on web POST logout is blocked without clearing/deleting session.
		mockMvc.perform(post("/api/v1/auth/logout").cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
		mockMvc.perform(post("/api/v1/auth/logout")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
		assertThat(authProbeSupport.sessionExists(session.sessionId())).isTrue();

		// Valid logout deletes session row and returns Max-Age=0 cookie.
		MvcResult logoutResult = mockMvc.perform(post("/api/v1/auth/logout")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();

		String clearedHeader = logoutResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		assertThat(clearedHeader)
			.contains(authProperties.cookieName() + "=")
			.contains("Max-Age=0")
			.contains("HttpOnly")
			.contains("Secure")
			.contains("SameSite=Strict");

		assertThat(authProbeSupport.sessionExists(session.sessionId())).isFalse();

		mockMvc.perform(get("/api/v1/me").cookie(cookie))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		// Calling logout again with an already-deleted/expired session cookie stays idempotent (204 + clear cookie).
		MvcResult repeatLogout = mockMvc.perform(post("/api/v1/auth/logout")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();
		assertThat(repeatLogout.getResponse().getHeader(HttpHeaders.SET_COOKIE))
			.contains(authProperties.cookieName() + "=")
			.contains("Max-Age=0");
	}

	@Test
	void concurrentWrongPasswordsSerializeViaRowLockAndLockAtExactlyFiveAttempts() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "concurrent.lockout", "Cán bộ Concurrent", TEST_CREDENTIAL, false
		);

		record LoginOutcome(int status, String code) {
		}

		int totalThreads = 8;
		CountDownLatch readyLatch = new CountDownLatch(totalThreads);
		CountDownLatch startLatch = new CountDownLatch(1);
		List<LoginOutcome> outcomes = new ArrayList<>();

		try (ExecutorService pool = Executors.newFixedThreadPool(totalThreads)) {
			List<Future<LoginOutcome>> futures = new ArrayList<>();
			for (int i = 0; i < totalThreads; i++) {
				final String payload = loginJson("concurrent.lockout", WRONG_CREDENTIAL + "-" + i);
				futures.add(pool.submit(() -> {
					readyLatch.countDown();
					if (!startLatch.await(10, TimeUnit.SECONDS)) {
						throw new IllegalStateException("Timed out waiting to start concurrent login burst");
					}
					MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content(payload))
						.andReturn();
					int status = result.getResponse().getStatus();
					String code = jsonMapper.readTree(result.getResponse().getContentAsString())
						.path("code")
						.asString();
					return new LoginOutcome(status, code);
				}));
			}

			assertThat(readyLatch.await(10, TimeUnit.SECONDS)).isTrue();
			startLatch.countDown();

			for (Future<LoginOutcome> future : futures) {
				outcomes.add(future.get(30, TimeUnit.SECONDS));
			}
		}

		long unauthorizedCount = outcomes.stream()
			.filter(o -> o.status() == 401 && "UNAUTHENTICATED".equals(o.code()))
			.count();
		long lockedCount = outcomes.stream()
			.filter(o -> o.status() == 429 && "LOGIN_LOCKED".equals(o.code()))
			.count();
		assertThat(outcomes).hasSize(totalThreads);
		assertThat(unauthorizedCount).isEqualTo(5);
		assertThat(lockedCount).isEqualTo(3);
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isAfter(Instant.now());
		assertThat(authProbeSupport.countAllSessions()).isZero();
	}
}
