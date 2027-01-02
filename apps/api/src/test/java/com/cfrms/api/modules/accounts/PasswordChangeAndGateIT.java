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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.GuardProbeControllers;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class PasswordChangeAndGateIT {

	private static final String INITIAL_FIXTURE = "test-only-initial-fixture";
	private static final String UPDATED_FIXTURE = "test-only-updated-fixture";
	private static final String THIRD_FIXTURE = "test-only-third-fixture";
	private static final String WRONG_FIXTURE = "test-only-wrong-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private LoginRateLimiter loginRateLimiter;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private SettingsService settingsService;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
	}

	private String changePasswordJson(String currentVal, String nextVal) throws Exception {
		return jsonMapper.writeValueAsString(new ChangePasswordRequest(currentVal, nextVal));
	}

	private String loginJson(String username, String credential) throws Exception {
		return jsonMapper.writeValueAsString(new LoginRequest(username, credential));
	}

	@Test
	void mustChangePasswordBlocksOtherRoutesWith403WhileAllowingMeChangePasswordAndLogout() throws Exception {
		UUID adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN, "first.admin", "Admin Mới", INITIAL_FIXTURE, true
		);
		CreatedSession session = authProbeSupport.createSession(adminId, Role.ADMIN);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());

		// Other routes are blocked with 403 PASSWORD_CHANGE_REQUIRED.
		mockMvc.perform(get("/api/v1/config").cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(get("/api/v1/admin/__test-guard").cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(post("/api/v1/admin/__test-guard")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(get("/api/v1/me/__test-guard").cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		// Missing X-Client on POST /me/password is rejected with 403 FORBIDDEN (CSRF guard).
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		// GET /api/v1/me IS allowed and reports mustChangePassword = true.
		mockMvc.perform(get("/api/v1/me").cookie(cookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mustChangePassword").value(true));

		// POST /api/v1/auth/logout IS also allowed during forced password change, and invalidates cookie.
		mockMvc.perform(post("/api/v1/auth/logout")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/me").cookie(cookie))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void validPasswordChangeHashesWithArgon2ClearsFlagKeepsCurrentSessionAndRevokesOthers() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "change.officer", "Cán bộ Đổi MK", INITIAL_FIXTURE, true
		);
		UUID bystanderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "bystander.leader", "Lãnh đạo Khác", INITIAL_FIXTURE, false
		);
		CreatedSession currentSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		CreatedSession otherSession1 = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		CreatedSession otherSession2 = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		CreatedSession bystanderSession = authProbeSupport.createSession(bystanderId, Role.WARD_LEADER);

		Cookie currentCookie = new Cookie(authProperties.cookieName(), currentSession.rawToken());

		MvcResult firstChangeResult = mockMvc.perform(post("/api/v1/me/password")
				.cookie(currentCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();

		String firstSetCookie = firstChangeResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		assertThat(firstSetCookie)
			.contains(authProperties.cookieName() + "=")
			.contains("HttpOnly")
			.contains("Secure")
			.contains("SameSite=Strict");
		Cookie rotatedCookie = firstChangeResult.getResponse().getCookie(authProperties.cookieName());
		assertThat(rotatedCookie).isNotNull();
		assertThat(rotatedCookie.getValue()).isNotBlank().isNotEqualTo(currentSession.rawToken());

		String storedHash = authProbeSupport.getPasswordHash(officerId);
		assertThat(storedHash).startsWith("$argon2id$");
		assertThat(passwordEncoder.matches(UPDATED_FIXTURE, storedHash)).isTrue();
		assertThat(passwordEncoder.matches(INITIAL_FIXTURE, storedHash)).isFalse();
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isFalse();

		// Current session row stays active under a rotated token; own other sessions are deleted;
		// another user's session stays intact; previous token is rejected.
		assertThat(authProbeSupport.sessionExists(currentSession.sessionId())).isTrue();
		assertThat(authProbeSupport.sessionExists(otherSession1.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(otherSession2.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(bystanderSession.sessionId())).isTrue();

		mockMvc.perform(get("/api/v1/me").cookie(currentCookie))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		mockMvc.perform(get("/api/v1/me").cookie(rotatedCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mustChangePassword").value(false));

		mockMvc.perform(get("/api/v1/officer/__test-guard").cookie(rotatedCookie))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/me")
				.cookie(new Cookie(authProperties.cookieName(), otherSession1.rawToken())))
			.andExpect(status().isUnauthorized());

		// Voluntary subsequent password change (when mustChangePassword is already false) works and rotates again.
		MvcResult secondChangeResult = mockMvc.perform(post("/api/v1/me/password")
				.cookie(rotatedCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(UPDATED_FIXTURE, THIRD_FIXTURE)))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();
		Cookie secondRotatedCookie = secondChangeResult.getResponse().getCookie(authProperties.cookieName());
		assertThat(secondRotatedCookie).isNotNull();
		assertThat(secondRotatedCookie.getValue()).isNotBlank().isNotEqualTo(rotatedCookie.getValue());
		assertThat(passwordEncoder.matches(THIRD_FIXTURE, authProbeSupport.getPasswordHash(officerId))).isTrue();
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isFalse();

		mockMvc.perform(get("/api/v1/me").cookie(rotatedCookie))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/v1/me").cookie(secondRotatedCookie))
			.andExpect(status().isOk());

		// Old password no longer logs in; latest password succeeds.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("change.officer", UPDATED_FIXTURE)))
			.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("change.officer", THIRD_FIXTURE)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.mustChangePassword").value(false));
	}

	@Test
	void invalidPasswordChangeReturns400WithFieldErrorsWithoutMutatingPasswordOrFlag() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "badchange.officer", "Cán bộ Validate", INITIAL_FIXTURE, true
		);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());
		String hashBefore = authProbeSupport.getPasswordHash(officerId);

		// Wrong current password + too short new password (7 chars boundary) -> 400 with exact field names.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(WRONG_FIXTURE, "abcdefg")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields.length()").value(2))
			.andExpect(jsonPath("$.fields[0].field").value("currentPassword"))
			.andExpect(jsonPath("$.fields[1].field").value("newPassword"));
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(1);

		// 7 non-BMP code points (14 UTF-16 code units) are still rejected as shorter than 8 characters.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, "😀".repeat(7))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("newPassword"));
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(1);

		// Blank inputs fail Bean Validation cleanly; toString() / Outcome.Changed.toString() never expose secrets.
		assertThat(new ChangePasswordRequest(INITIAL_FIXTURE, UPDATED_FIXTURE).toString())
			.doesNotContain(INITIAL_FIXTURE)
			.doesNotContain(UPDATED_FIXTURE);
		assertThat(new ChangePasswordUseCase.Outcome.Changed("secret-raw-session-token").toString())
			.doesNotContain("secret-raw-session-token");
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson("   ", "   ")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

		// Reusing current password as new password (with valid currentPassword) -> 400 without incrementing failedAttempts.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, INITIAL_FIXTURE)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("newPassword"));

		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(1);
		assertThat(authProbeSupport.getPasswordHash(officerId)).isEqualTo(hashBefore);
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isTrue();

		// 8-character boundary succeeds and resets failed_attempts to 0.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, "abcdefgh")))
			.andExpect(status().isNoContent());
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isZero();
	}

	@Test
	void repeatedWrongCurrentPasswordLocksAccountWith429() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "guess.officer", "Cán bộ Đoán MK", INITIAL_FIXTURE, false
		);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());
		String hashBefore = authProbeSupport.getPasswordHash(officerId);

		for (int attempt = 1; attempt <= 5; attempt++) {
			mockMvc.perform(post("/api/v1/me/password")
					.cookie(cookie)
					.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
					.contentType(MediaType.APPLICATION_JSON)
					.content(changePasswordJson(WRONG_FIXTURE + "-" + attempt, UPDATED_FIXTURE)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("currentPassword"));
		}

		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isAfter(Instant.now());

		// 6th attempt is rejected with 429 LOGIN_LOCKED even with the correct current password.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.code").value("LOGIN_LOCKED"))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);
		assertThat(authProbeSupport.getPasswordHash(officerId)).isEqualTo(hashBefore);

		// Login is also locked for the same 15-minute lockout window.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("guess.officer", INITIAL_FIXTURE)))
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.code").value("LOGIN_LOCKED"));

		// After the lockout expires, valid password change succeeds, rotates cookie, and resets counter.
		authProbeSupport.setLockedUntil(officerId, Instant.now().minus(1, ChronoUnit.SECONDS));
		MvcResult postExpiryResult = mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isNoContent())
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();
		assertThat(postExpiryResult.getResponse().getCookie(authProperties.cookieName())).isNotNull();
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isZero();
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();
	}

	@Test
	void mobileTaskAssigneePasswordChangeKeepsBearerTokenWithoutSetCookie() throws Exception {
		UUID assigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "mobile.assignee", "Cán bộ Mobile", INITIAL_FIXTURE, false
		);
		CreatedSession currentSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);
		CreatedSession otherSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);
		String originalTokenHash = authProbeSupport.getSessionTokenHash(currentSession.sessionId());
		String appVersion = settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);

		mockMvc.perform(post("/api/v1/me/password")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + currentSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion)
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isNoContent())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

		assertThat(authProbeSupport.sessionExists(currentSession.sessionId())).isTrue();
		assertThat(authProbeSupport.sessionExists(otherSession.sessionId())).isFalse();
		assertThat(authProbeSupport.getSessionTokenHash(currentSession.sessionId())).isEqualTo(originalTokenHash);
		assertThat(passwordEncoder.matches(UPDATED_FIXTURE, authProbeSupport.getPasswordHash(assigneeId))).isTrue();

		mockMvc.perform(get("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + currentSession.rawToken())
				.header("X-App-Version", appVersion))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"));
	}

	@Test
	void concurrentWrongCurrentPasswordsLockAtExactlyFiveAttempts() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "concurrent.pwchange", "Cán bộ Song Song", INITIAL_FIXTURE, false
		);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());

		record AttemptOutcome(int status, String code) {
		}

		int totalThreads = 8;
		CountDownLatch readyLatch = new CountDownLatch(totalThreads);
		CountDownLatch startLatch = new CountDownLatch(1);
		List<AttemptOutcome> outcomes = new ArrayList<>();

		try (ExecutorService pool = Executors.newFixedThreadPool(totalThreads)) {
			List<Future<AttemptOutcome>> futures = new ArrayList<>();
			for (int i = 0; i < totalThreads; i++) {
				final String payload = changePasswordJson(WRONG_FIXTURE + "-" + i, UPDATED_FIXTURE);
				futures.add(pool.submit(() -> {
					readyLatch.countDown();
					if (!startLatch.await(10, TimeUnit.SECONDS)) {
						throw new IllegalStateException("Timed out waiting to start concurrent password burst");
					}
					MvcResult result = mockMvc.perform(post("/api/v1/me/password")
							.cookie(cookie)
							.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
							.contentType(MediaType.APPLICATION_JSON)
							.content(payload))
						.andReturn();
					int status = result.getResponse().getStatus();
					String code = jsonMapper.readTree(result.getResponse().getContentAsString())
						.path("code")
						.asString();
					return new AttemptOutcome(status, code);
				}));
			}

			assertThat(readyLatch.await(10, TimeUnit.SECONDS)).isTrue();
			startLatch.countDown();

			for (Future<AttemptOutcome> future : futures) {
				outcomes.add(future.get(30, TimeUnit.SECONDS));
			}
		}

		long rejectedCount = outcomes.stream()
			.filter(o -> o.status() == 400 && "VALIDATION_FAILED".equals(o.code()))
			.count();
		long lockedCount = outcomes.stream()
			.filter(o -> o.status() == 429 && "LOGIN_LOCKED".equals(o.code()))
			.count();
		assertThat(outcomes).hasSize(totalThreads);
		assertThat(rejectedCount).isEqualTo(5);
		assertThat(lockedCount).isEqualTo(3);
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isEqualTo(5);
		assertThat(authProbeSupport.getLockedUntil(officerId)).isAfter(Instant.now());
	}
}
