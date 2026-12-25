package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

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
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class MobileAuthLoginLogoutIT {

	private static final String TEST_CREDENTIAL = "test-only-login-fixture";
	private static final String WRONG_CREDENTIAL = "test-only-wrong-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private LoginRateLimiter loginRateLimiter;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private SettingsService settingsService;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
		loginRateLimiter.clear();
	}

	private String loginJson(String username, String credential) throws Exception {
		return jsonMapper.writeValueAsString(new LoginRequest(username, credential));
	}

	private String appVersion() {
		return settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);
	}

	private long countDeviceTokens(String token) {
		Long count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM device_token WHERE token = ?", Long.class, token
		);
		return count == null ? 0L : count;
	}

	private UUID deviceTokenOwner(String token) {
		return jdbcTemplate.queryForObject(
			"SELECT user_id FROM device_token WHERE token = ?", UUID.class, token
		);
	}

	@Test
	void taskAssigneeMobileLoginReturnsBearerTokenWithoutSetCookie() throws Exception {
		UUID kthtdtId = jdbcTemplate.queryForObject("SELECT id FROM unit WHERE code = 'KTHTDT'", UUID.class);
		UUID userId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "mobile.assignee", "Cán bộ Mobile", TEST_CREDENTIAL, false
		);
		jdbcTemplate.update(
			"UPDATE \"user\" SET unit_id = ?, position = ?, year_of_birth = ?, phone = ?, email = ? WHERE id = ?",
			kthtdtId, "Chuyên viên", 1990, "0901234567", "mobile@hoaxuan.gov.vn", userId
		);

		MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("mobile.assignee", TEST_CREDENTIAL)))
			.andExpect(status().isOk())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andExpect(jsonPath("$.user.id").value(userId.toString()))
			.andExpect(jsonPath("$.user.role").value("TASK_ASSIGNEE"))
			.andExpect(jsonPath("$.user.mustChangePassword").value(false))
			.andExpect(jsonPath("$.user.unitId").value(kthtdtId.toString()))
			.andExpect(jsonPath("$.user.unitCode").value("KTHTDT"))
			.andExpect(jsonPath("$.user.position").value("Chuyên viên"))
			.andExpect(jsonPath("$.user.yearOfBirth").value(1990))
			.andExpect(jsonPath("$.user.phone").value("0901234567"))
			.andExpect(jsonPath("$.user.email").value("mobile@hoaxuan.gov.vn"))
			.andExpect(jsonPath("$.token").isString())
			.andReturn();

		JsonNode body = jsonMapper.readTree(loginResult.getResponse().getContentAsString());
		String token = body.get("token").asString();
		assertThat(token).isNotBlank();
		assertThat(authProbeSupport.countAllSessions()).isEqualTo(1);

		mockMvc.perform(get("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value("mobile.assignee"));
	}

	@Test
	void webRoleLoginOnMobileReturnsWrongPlatformAndCreatesNoSession() throws Exception {
		authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "web.officer", "Cán bộ Web", TEST_CREDENTIAL, false
		);

		mockMvc.perform(post("/api/v1/auth/login")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("web.officer", TEST_CREDENTIAL)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.WEB.wrongPlatformMessage()))
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andExpect(jsonPath("$.token").doesNotExist());

		assertThat(authProbeSupport.countAllSessions()).isZero();
	}

	@Test
	void mobileLoginWrongPasswordStaysUnauthenticated() throws Exception {
		authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "mobile.bad", "Cán bộ Sai", TEST_CREDENTIAL, false
		);

		mockMvc.perform(post("/api/v1/auth/login")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("mobile.bad", WRONG_CREDENTIAL)))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.INVALID_CREDENTIALS));

		assertThat(authProbeSupport.countAllSessions()).isZero();
	}

	@Test
	void registerDeviceTokenReassignsExistingTokenAndRejectsNonAssignee() throws Exception {
		UUID first = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "assignee.one", "Người nhận 1", TEST_CREDENTIAL, false
		);
		UUID second = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "assignee.two", "Người nhận 2", TEST_CREDENTIAL, false
		);
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "officer.token", "Cán bộ Web Token", TEST_CREDENTIAL, false
		);
		CreatedSession firstSession = authProbeSupport.createSession(first, Role.TASK_ASSIGNEE);
		CreatedSession secondSession = authProbeSupport.createSession(second, Role.TASK_ASSIGNEE);
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		String fcm = "fcm-shared-token-1";

		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + firstSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + fcm + "\"}"))
			.andExpect(status().isNoContent());

		assertThat(countDeviceTokens(fcm)).isEqualTo(1);
		assertThat(deviceTokenOwner(fcm)).isEqualTo(first);

		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + secondSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + fcm + "\"}"))
			.andExpect(status().isNoContent());

		assertThat(countDeviceTokens(fcm)).isEqualTo(1);
		assertThat(deviceTokenOwner(fcm)).isEqualTo(second);

		mockMvc.perform(post("/api/v1/assignee/device-token")
				.cookie(new Cookie(authProperties.cookieName(), officerSession.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + fcm + "\"}"))
			.andExpect(status().isForbidden());
	}

	@Test
	void mobileLogoutRevokesSessionAndDeletesOwnedDeviceTokenOnly() throws Exception {
		UUID actorId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "logout.actor", "Người nhận Logout", TEST_CREDENTIAL, false
		);
		UUID otherId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "logout.other", "Người nhận Khác", TEST_CREDENTIAL, false
		);
		CreatedSession actorSession = authProbeSupport.createSession(actorId, Role.TASK_ASSIGNEE);
		CreatedSession otherSession = authProbeSupport.createSession(otherId, Role.TASK_ASSIGNEE);
		String ownedToken = "fcm-owned-logout";
		String reassignedToken = "fcm-reassigned-logout";

		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + actorSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + ownedToken + "\"}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + actorSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + reassignedToken + "\"}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + otherSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + reassignedToken + "\"}"))
			.andExpect(status().isNoContent());
		assertThat(deviceTokenOwner(reassignedToken)).isEqualTo(otherId);

		mockMvc.perform(post("/api/v1/auth/logout")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + actorSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"deviceToken\":\"" + ownedToken + "\"}"))
			.andExpect(status().isNoContent());

		assertThat(authProbeSupport.sessionExists(actorSession.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(otherSession.sessionId())).isTrue();
		assertThat(countDeviceTokens(ownedToken)).isZero();
		assertThat(countDeviceTokens(reassignedToken)).isEqualTo(1);
		assertThat(deviceTokenOwner(reassignedToken)).isEqualTo(otherId);
	}

	@Test
	void mobileLogoutWithoutDeviceTokenStillRevokesSession() throws Exception {
		UUID actorId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "logout.bare", "Người nhận Bare", TEST_CREDENTIAL, false
		);
		CreatedSession session = authProbeSupport.createSession(actorId, Role.TASK_ASSIGNEE);

		mockMvc.perform(post("/api/v1/auth/logout")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion()))
			.andExpect(status().isNoContent());

		assertThat(authProbeSupport.sessionExists(session.sessionId())).isFalse();
	}

	@Test
	void mobileLogoutDoesNotDeleteReassignedDeviceTokenWhenClientStillSendsIt() throws Exception {
		UUID actorId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "logout.race", "Người nhận Race", TEST_CREDENTIAL, false
		);
		UUID otherId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "logout.race2", "Người nhận Race 2", TEST_CREDENTIAL, false
		);
		CreatedSession actorSession = authProbeSupport.createSession(actorId, Role.TASK_ASSIGNEE);
		CreatedSession otherSession = authProbeSupport.createSession(otherId, Role.TASK_ASSIGNEE);
		String shared = "fcm-logout-race";

		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + actorSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + shared + "\"}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/assignee/device-token")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + otherSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"" + shared + "\"}"))
			.andExpect(status().isNoContent());

		mockMvc.perform(post("/api/v1/auth/logout")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + actorSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", appVersion())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"deviceToken\":\"" + shared + "\"}"))
			.andExpect(status().isNoContent());

		assertThat(authProbeSupport.sessionExists(actorSession.sessionId())).isFalse();
		assertThat(countDeviceTokens(shared)).isEqualTo(1);
		assertThat(deviceTokenOwner(shared)).isEqualTo(otherId);
	}
}
