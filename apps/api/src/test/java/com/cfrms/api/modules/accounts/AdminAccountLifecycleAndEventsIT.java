package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.history.HistoryEventType;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class AdminAccountLifecycleAndEventsIT {

	private static final String ADMIN_CREDENTIAL = "test-only-admin-fixture";
	private static final String STAFF_CREDENTIAL = "test-only-staff-fixture";
	private static final String RESET_CREDENTIAL = "test-only-reset-secret-9988";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private CredentialService credentialService;

	@Autowired
	private JsonMapper jsonMapper;

	private UUID adminId;
	private Cookie adminCookie;

	@BeforeEach
	void setUp() {
		authProbeSupport.cleanAuthTables();
		adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.root",
			"Quản trị viên chính",
			ADMIN_CREDENTIAL,
			false
		);
		CreatedSession session = authProbeSupport.createSession(adminId, Role.ADMIN);
		adminCookie = new Cookie(authProperties.cookieName(), session.rawToken());
	}

	@AfterEach
	void tearDown() {
		authProbeSupport.cleanAuthTables();
	}

	private MockHttpServletRequestBuilder withWebClientHeader(MockHttpServletRequestBuilder builder) {
		return builder.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue());
	}

	private void insertDeviceToken(UUID userId, String token) {
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
		jdbcTemplate.update(
			"INSERT INTO device_token (id, user_id, token, created_at, updated_at) VALUES (?, ?, ?, ?, ?)",
			UUID.randomUUID(), userId, token, now, now
		);
	}

	private int countDeviceTokens(UUID userId) {
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM device_token WHERE user_id = ?",
			Integer.class,
			userId
		);
		return count != null ? count : 0;
	}

	private String loginPayload(String username, String secret) throws Exception {
		return jsonMapper.writeValueAsString(Map.of(
			"username", username,
			"password", secret
		));
	}

	private String resetPayload(String secret) throws Exception {
		return jsonMapper.writeValueAsString(Map.of("newPassword", secret));
	}

	@Test
	void lockRevokesSessionsAndDeviceTokensBlocksLoginAndUnlockRestoresAccess() throws Exception {
		UUID staffId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE,
			"cb.lock.target",
			"Cán bộ Cần Khóa",
			STAFF_CREDENTIAL,
			false
		);
		CreatedSession staffSession = authProbeSupport.createSession(staffId, Role.TASK_ASSIGNEE);
		insertDeviceToken(staffId, "fcm-token-target-1");
		insertDeviceToken(staffId, "fcm-token-target-2");
		insertDeviceToken(adminId, "fcm-token-admin-untouched");

		// AC1: Lock succeeds, sets lockedAt, removes sessions & device tokens.
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", staffId))
				.cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(staffId.toString()))
			.andExpect(jsonPath("$.locked").value(true))
			.andExpect(jsonPath("$.lockedAt").isNotEmpty());

		assertThat(authProbeSupport.countSessionsForUser(staffId)).isZero();
		assertThat(countDeviceTokens(staffId)).isZero();
		assertThat(countDeviceTokens(adminId)).isEqualTo(1);

		// Old session gets 401.
		mockMvc.perform(get("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + staffSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MOBILE.wireValue()))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		// AC1: Re-login blocked with ACCOUNT_LOCKED.
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER,
			"cb.officer.lock",
			"Cán bộ Phường Khóa",
			STAFF_CREDENTIAL,
			false
		);
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie officerCookie = new Cookie(authProperties.cookieName(), officerSession.rawToken());

		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", officerId))
				.cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.locked").value(true));

		mockMvc.perform(get("/api/v1/me").cookie(officerCookie))
			.andExpect(status().isUnauthorized());

		mockMvc.perform(withWebClientHeader(post("/api/v1/auth/login"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload("cb.officer.lock", STAFF_CREDENTIAL)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("ACCOUNT_LOCKED"));

		// AC4: Locking an already-locked account returns 409 INVALID_STATE.
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", officerId))
				.cookie(adminCookie))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));

		// AC2: Unlock restores login with original password.
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/unlock", officerId))
				.cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.locked").value(false))
			.andExpect(jsonPath("$.lockedAt").doesNotExist());

		mockMvc.perform(withWebClientHeader(post("/api/v1/auth/login"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload("cb.officer.lock", STAFF_CREDENTIAL)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.id").value(officerId.toString()));

		// AC4: Unlocking an active account returns 409 INVALID_STATE.
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/unlock", officerId))
				.cookie(adminCookie))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));

		// Verify ACCOUNT_LOCKED and ACCOUNT_UNLOCKED events persisted in history_event.
		Integer lockedEvents = jdbcTemplate.queryForObject("""
			SELECT COUNT(*) FROM history_event
			WHERE scope = 'ACCOUNT' AND event_type = 'ACCOUNT_LOCKED'
			  AND actor_type = 'USER' AND actor_user_id = ?
			  AND payload ->> 'targetUserId' = ?
			""", Integer.class, adminId, staffId.toString());
		Integer unlockedEvents = jdbcTemplate.queryForObject("""
			SELECT COUNT(*) FROM history_event
			WHERE scope = 'ACCOUNT' AND event_type = 'ACCOUNT_UNLOCKED'
			  AND actor_type = 'USER' AND actor_user_id = ?
			  AND payload ->> 'targetUserId' = ?
			""", Integer.class, adminId, officerId.toString());
		assertThat(lockedEvents).isEqualTo(1);
		assertThat(unlockedEvents).isEqualTo(1);
	}

	@Test
	void resetPasswordUpdatesHashForcesChangeClearsLockoutRevokesSessionsAndNeverLeaksPassword() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER,
			"cb.reset",
			"Cán bộ Quên MK",
			STAFF_CREDENTIAL,
			false
		);
		CreatedSession oldSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie oldCookie = new Cookie(authProperties.cookieName(), oldSession.rawToken());

		// Simulate 5 failed attempts and 15-minute temporary lockout.
		jdbcTemplate.update(
			"UPDATE credential SET failed_attempts = 5, locked_until = ? WHERE user_id = ?",
			OffsetDateTime.ofInstant(Instant.now().plusSeconds(900), ZoneOffset.UTC),
			officerId
		);

		Logger appLogger = (Logger) LoggerFactory.getLogger("com.cfrms.api");
		ListAppender<ILoggingEvent> logAppender = new ListAppender<>();
		logAppender.start();
		appLogger.addAppender(logAppender);
		try {
			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/reset-password", officerId))
					.cookie(adminCookie)
					.contentType(MediaType.APPLICATION_JSON)
					.content(resetPayload(RESET_CREDENTIAL)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(officerId.toString()))
				.andExpect(jsonPath("$.mustChangePassword").value(true));
		}
		finally {
			appLogger.detachAppender(logAppender);
		}

		// Verify DB credential state.
		assertThat(authProbeSupport.isMustChangePassword(officerId)).isTrue();
		assertThat(authProbeSupport.getFailedAttempts(officerId)).isZero();
		assertThat(authProbeSupport.getLockedUntil(officerId)).isNull();
		assertThat(credentialService.matchesPassword(RESET_CREDENTIAL, authProbeSupport.getPasswordHash(officerId)))
			.isTrue();
		assertThat(authProbeSupport.countSessionsForUser(officerId)).isZero();

		// Old session cookie gets 401.
		mockMvc.perform(get("/api/v1/me").cookie(oldCookie))
			.andExpect(status().isUnauthorized());

		// Login with new password succeeds immediately (no 15m lockout) and requires password change.
		mockMvc.perform(withWebClientHeader(post("/api/v1/auth/login"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload("cb.reset", RESET_CREDENTIAL)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.user.mustChangePassword").value(true));

		// Password must NOT appear in history_event payload or logs.
		String eventPayload = jdbcTemplate.queryForObject("""
			SELECT payload::text FROM history_event
			WHERE scope = 'ACCOUNT' AND event_type = 'ACCOUNT_PASSWORD_RESET'
			  AND payload ->> 'targetUserId' = ?
			ORDER BY occurred_at DESC LIMIT 1
			""", String.class, officerId.toString());
		assertThat(eventPayload).isNotNull().doesNotContain(RESET_CREDENTIAL);

		List<String> logMessages = logAppender.list.stream()
			.map(ILoggingEvent::getFormattedMessage)
			.toList();
		assertThat(logMessages).noneMatch(msg -> msg.contains(RESET_CREDENTIAL));
	}

	@Test
	void enforcesSelfLockNotFoundAndRoleAuthorizationRules() throws Exception {
		// AC6: Admin cannot lock self.
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", adminId))
				.cookie(adminCookie))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CANNOT_LOCK_SELF"));

		// Admin cannot self-reset password (must use change-password flow).
		String adminHashBefore = authProbeSupport.getPasswordHash(adminId);
		int adminSessionsBefore = authProbeSupport.countSessionsForUser(adminId);
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/reset-password", adminId))
				.cookie(adminCookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content(resetPayload(RESET_CREDENTIAL)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CONFLICT"));
		assertThat(authProbeSupport.getPasswordHash(adminId)).isEqualTo(adminHashBefore);
		assertThat(authProbeSupport.countSessionsForUser(adminId)).isEqualTo(adminSessionsBefore);

		// AC7: Unknown ID and RESIDENT ID return 404 on lock, unlock, and reset-password.
		UUID unknownId = UUID.randomUUID();
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-resident-15");

		for (UUID targetId : List.of(unknownId, residentId)) {
			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", targetId))
					.cookie(adminCookie))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/unlock", targetId))
					.cookie(adminCookie))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/reset-password", targetId))
					.cookie(adminCookie)
					.contentType(MediaType.APPLICATION_JSON)
					.content(resetPayload(RESET_CREDENTIAL)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
		}

		// AC7: Non-ADMIN roles receive 403 on all three write commands.
		UUID targetStaffId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "cb.target.authz", "Target", STAFF_CREDENTIAL, false
		);

		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "cb.caller", "Officer", STAFF_CREDENTIAL, false
		);
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie officerCookie = new Cookie(authProperties.cookieName(), officerSession.rawToken());

		UUID leaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "ld.caller", "Leader", STAFF_CREDENTIAL, false
		);
		CreatedSession leaderSession = authProbeSupport.createSession(leaderId, Role.WARD_LEADER);
		Cookie leaderCookie = new Cookie(authProperties.cookieName(), leaderSession.rawToken());

		UUID assigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "kt.caller", "Assignee", STAFF_CREDENTIAL, false
		);
		CreatedSession assigneeSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		for (Cookie cookie : List.of(officerCookie, leaderCookie)) {
			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", targetStaffId)).cookie(cookie))
				.andExpect(status().isForbidden());
			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/unlock", targetStaffId)).cookie(cookie))
				.andExpect(status().isForbidden());
			mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/reset-password", targetStaffId))
					.cookie(cookie)
					.contentType(MediaType.APPLICATION_JSON)
					.content(resetPayload(RESET_CREDENTIAL)))
				.andExpect(status().isForbidden());
		}

		for (CreatedSession bearerSession : List.of(assigneeSession, residentSession)) {
			mockMvc.perform(post("/api/v1/admin/users/{id}/lock", targetStaffId)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerSession.rawToken())
					.header("X-App-Version", "0.1.0"))
				.andExpect(status().isForbidden());
			mockMvc.perform(post("/api/v1/admin/users/{id}/unlock", targetStaffId)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerSession.rawToken())
					.header("X-App-Version", "0.1.0"))
				.andExpect(status().isForbidden());
			mockMvc.perform(post("/api/v1/admin/users/{id}/reset-password", targetStaffId)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerSession.rawToken())
					.header("X-App-Version", "0.1.0")
					.contentType(MediaType.APPLICATION_JSON)
					.content(resetPayload(RESET_CREDENTIAL)))
				.andExpect(status().isForbidden());
		}
	}

	@Test
	void noDeleteRouteAndAllUserForeignKeysEnforceRestrict() throws Exception {
		UUID staffId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "cb.nodelete", "Không Xóa", STAFF_CREDENTIAL, false
		);

		// AC8: DELETE route does not exist (405 Method Not Allowed on /{id}).
		mockMvc.perform(withWebClientHeader(delete("/api/v1/admin/users/{id}", staffId))
				.cookie(adminCookie))
			.andExpect(status().isMethodNotAllowed());

		// AC8: Every FK referencing "user" uses ON DELETE RESTRICT (confdeltype = 'r').
		List<Map<String, Object>> fks = jdbcTemplate.queryForList("""
			SELECT conrelid::regclass::text AS table_name,
			       conname AS constraint_name,
			       confdeltype AS delete_action
			FROM pg_constraint
			WHERE contype = 'f'
			  AND confrelid = '"user"'::regclass
			ORDER BY table_name, constraint_name
			""");
		assertThat(fks).isNotEmpty();
		assertThat(fks).extracting(row -> row.get("table_name").toString())
			.contains("session", "credential", "notification", "device_token", "image");
		assertThat(fks).allSatisfy(row ->
			assertThat(row.get("delete_action").toString()).isEqualTo("r")
		);

		// Attempting to delete referenced user fails at DB level.
		assertThatThrownBy(() -> jdbcTemplate.update("DELETE FROM \"user\" WHERE id = ?", staffId))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void accountEventsEndpointsReturnNewestFirstPageResultAndEnforceRoleScope() throws Exception {
		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "cb.events.officer", "Cán bộ Phường", STAFF_CREDENTIAL, false
		);
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie officerCookie = new Cookie(authProperties.cookieName(), officerSession.rawToken());

		UUID leaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "ld.events.leader", "Lãnh đạo Phường", STAFF_CREDENTIAL, false
		);
		CreatedSession leaderSession = authProbeSupport.createSession(leaderId, Role.WARD_LEADER);
		Cookie leaderCookie = new Cookie(authProperties.cookieName(), leaderSession.rawToken());

		UUID assigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "kt.events.assignee", "Cán bộ Hiện trường", STAFF_CREDENTIAL, false
		);
		CreatedSession assigneeSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);

		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-events-resident");
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		// Create -> lock -> unlock -> reset-password sequence via real API endpoints (AC9).
		String createBody = jsonMapper.writeValueAsString(Map.of(
			"username", "cb.events.target",
			"fullName", "Tài khoản Mục tiêu",
			"role", Role.WARD_OFFICER.name(),
			"initialPassword", STAFF_CREDENTIAL
		));
		String createdJson = mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users"))
				.cookie(adminCookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content(createBody))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();
		UUID targetId = UUID.fromString(jsonMapper.readTree(createdJson).path("id").asString());

		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", targetId))
				.cookie(adminCookie))
			.andExpect(status().isOk());
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/unlock", targetId))
				.cookie(adminCookie))
			.andExpect(status().isOk());
		mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/reset-password", targetId))
				.cookie(adminCookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content(resetPayload(RESET_CREDENTIAL)))
			.andExpect(status().isOk());

		// AC9: ADMIN reads /api/v1/admin/account-events (newest first, paginated).
		String adminJson = mockMvc.perform(get("/api/v1/admin/account-events?page=1&pageSize=4")
				.cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.page").value(1))
			.andExpect(jsonPath("$.pageSize").value(4))
			.andExpect(jsonPath("$.items.length()").value(4))
			.andReturn()
			.getResponse()
			.getContentAsString();

		JsonNode adminRoot = jsonMapper.readTree(adminJson);
		assertThat(adminRoot.path("total").asLong()).isGreaterThanOrEqualTo(4L);
		assertThat(adminRoot.path("items").get(0).path("eventType").asString())
			.isEqualTo(HistoryEventType.ACCOUNT_PASSWORD_RESET.name());
		assertThat(adminRoot.path("items").get(0).path("actorUsername").asString()).isEqualTo("admin.root");
		assertThat(adminRoot.path("items").get(0).path("targetUsername").asString()).isEqualTo("cb.events.target");
		assertThat(adminRoot.path("items").get(1).path("eventType").asString())
			.isEqualTo(HistoryEventType.ACCOUNT_UNLOCKED.name());
		assertThat(adminRoot.path("items").get(2).path("eventType").asString())
			.isEqualTo(HistoryEventType.ACCOUNT_LOCKED.name());
		assertThat(adminRoot.path("items").get(3).path("eventType").asString())
			.isEqualTo(HistoryEventType.ACCOUNT_CREATED.name());

		Instant firstTs = Instant.parse(adminRoot.path("items").get(0).path("occurredAt").asString());
		Instant secondTs = Instant.parse(adminRoot.path("items").get(1).path("occurredAt").asString());
		Instant thirdTs = Instant.parse(adminRoot.path("items").get(2).path("occurredAt").asString());
		Instant fourthTs = Instant.parse(adminRoot.path("items").get(3).path("occurredAt").asString());
		assertThat(firstTs).isAfterOrEqualTo(secondTs);
		assertThat(secondTs).isAfterOrEqualTo(thirdTs);
		assertThat(thirdTs).isAfterOrEqualTo(fourthTs);

		// AC9: WARD_OFFICER and WARD_LEADER read /api/v1/officer/account-events.
		for (Cookie allowedCookie : List.of(officerCookie, leaderCookie)) {
			mockMvc.perform(get("/api/v1/officer/account-events?page=1&pageSize=4")
					.cookie(allowedCookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].eventType").value("ACCOUNT_PASSWORD_RESET"))
				.andExpect(jsonPath("$.items[1].eventType").value("ACCOUNT_UNLOCKED"))
				.andExpect(jsonPath("$.items[2].eventType").value("ACCOUNT_LOCKED"))
				.andExpect(jsonPath("$.items[3].eventType").value("ACCOUNT_CREATED"));
		}

		// AC9: TASK_ASSIGNEE and RESIDENT receive 403 on BOTH routes.
		for (CreatedSession denied : List.of(assigneeSession, residentSession)) {
			mockMvc.perform(get("/api/v1/admin/account-events")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + denied.rawToken())
					.header("X-App-Version", "0.1.0"))
				.andExpect(status().isForbidden());
			mockMvc.perform(get("/api/v1/officer/account-events")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + denied.rawToken())
					.header("X-App-Version", "0.1.0"))
				.andExpect(status().isForbidden());
		}

		// Cross-prefix isolation: officer/leader cannot hit /admin, admin cannot hit /officer.
		mockMvc.perform(get("/api/v1/admin/account-events").cookie(officerCookie))
			.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/v1/admin/account-events").cookie(leaderCookie))
			.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/v1/officer/account-events").cookie(adminCookie))
			.andExpect(status().isForbidden());

		// Pagination validation.
		mockMvc.perform(get("/api/v1/admin/account-events?page=0&pageSize=101").cookie(adminCookie))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
	}

	@Test
	void concurrentMutualAdminLockKeepsAtLeastOneActiveAdmin() throws Exception {
		UUID secondAdminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.second",
			"Quản trị viên thứ hai",
			ADMIN_CREDENTIAL,
			false
		);
		CreatedSession secondSession = authProbeSupport.createSession(secondAdminId, Role.ADMIN);
		Cookie secondAdminCookie = new Cookie(authProperties.cookieName(), secondSession.rawToken());

		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService pool = Executors.newFixedThreadPool(2);
		try {
			Future<Integer> lockSecondFuture = pool.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", secondAdminId))
						.cookie(adminCookie))
					.andReturn()
					.getResponse()
					.getStatus();
			});
			Future<Integer> lockFirstFuture = pool.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return mockMvc.perform(withWebClientHeader(post("/api/v1/admin/users/{id}/lock", adminId))
						.cookie(secondAdminCookie))
					.andReturn()
					.getResponse()
					.getStatus();
			});

			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();

			int status1 = lockSecondFuture.get(15, TimeUnit.SECONDS);
			int status2 = lockFirstFuture.get(15, TimeUnit.SECONDS);
			List<Integer> statuses = List.of(status1, status2);
			assertThat(statuses.stream().filter(s -> s == 200).count()).isEqualTo(1);
			assertThat(statuses.stream().filter(s -> s != 200).toList())
				.hasSize(1)
				.allSatisfy(s -> assertThat(s).isIn(401, 409));

			Integer activeAdmins = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM \"user\" WHERE role = 'ADMIN' AND locked_at IS NULL",
				Integer.class
			);
			assertThat(activeAdmins).isEqualTo(1);
		}
		finally {
			pool.shutdownNow();
			pool.awaitTermination(5, TimeUnit.SECONDS);
		}
	}
}
