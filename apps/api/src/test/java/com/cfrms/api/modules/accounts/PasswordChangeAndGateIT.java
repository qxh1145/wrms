package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.GuardProbeControllers;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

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

		mockMvc.perform(post("/api/v1/me/password")
				.cookie(currentCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, UPDATED_FIXTURE)))
			.andExpect(status().isNoContent());

		String storedHash = authProbeSupport.getPasswordHash(officerId);
		assertThat(storedHash).startsWith("$argon2id$");
		assertThat(passwordEncoder.matches(UPDATED_FIXTURE, storedHash)).isTrue();
		assertThat(passwordEncoder.matches(INITIAL_FIXTURE, storedHash)).isFalse();
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isFalse();

		// Current session remains valid; own other sessions are deleted; another user's session stays intact.
		assertThat(authProbeSupport.sessionExists(currentSession.sessionId())).isTrue();
		assertThat(authProbeSupport.sessionExists(otherSession1.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(otherSession2.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(bystanderSession.sessionId())).isTrue();

		mockMvc.perform(get("/api/v1/me").cookie(currentCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mustChangePassword").value(false));

		mockMvc.perform(get("/api/v1/officer/__test-guard").cookie(currentCookie))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/me")
				.cookie(new Cookie(authProperties.cookieName(), otherSession1.rawToken())))
			.andExpect(status().isUnauthorized());

		// Voluntary subsequent password change (when mustChangePassword is already false) works identically.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(currentCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(UPDATED_FIXTURE, THIRD_FIXTURE)))
			.andExpect(status().isNoContent());
		assertThat(passwordEncoder.matches(THIRD_FIXTURE, authProbeSupport.getPasswordHash(officerId))).isTrue();
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isFalse();

		// Old password no longer logs in; latest password succeeds.
		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("change.officer", UPDATED_FIXTURE)))
			.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("change.officer", THIRD_FIXTURE)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mustChangePassword").value(false));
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

		// Blank inputs fail Bean Validation cleanly; toString() never exposes passwords.
		assertThat(new ChangePasswordRequest(INITIAL_FIXTURE, UPDATED_FIXTURE).toString())
			.doesNotContain(INITIAL_FIXTURE)
			.doesNotContain(UPDATED_FIXTURE);
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson("   ", "   ")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

		// Reusing current password as new password -> 400 with newPassword field error.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, INITIAL_FIXTURE)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("newPassword"));

		assertThat(authProbeSupport.getPasswordHash(officerId)).isEqualTo(hashBefore);
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isTrue();

		// 8-character boundary succeeds.
		mockMvc.perform(post("/api/v1/me/password")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(changePasswordJson(INITIAL_FIXTURE, "abcdefgh")))
			.andExpect(status().isNoContent());
	}
}
