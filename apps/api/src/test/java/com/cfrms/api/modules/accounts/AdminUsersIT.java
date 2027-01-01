package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.hamcrest.Matchers;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class AdminUsersIT {

	private static final String ADMIN_CREDENTIAL = "test-only-admin-fixture";
	private static final String STAFF_CREDENTIAL = "test-only-staff-fixture";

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

	private UUID findUnitId(String code) {
		return jdbcTemplate.queryForObject(
			"SELECT id FROM unit WHERE code = ?",
			UUID.class,
			code
		);
	}

	private String createPayload(
		String username,
		String fullName,
		Role role,
		UUID unitId,
		String initialCredential
	) throws Exception {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("username", username);
		body.put("fullName", fullName);
		body.put("role", role != null ? role.name() : null);
		body.put("unitId", unitId != null ? unitId.toString() : null);
		body.put("initialPassword", initialCredential);
		return jsonMapper.writeValueAsString(body);
	}

	private String updatePayload(String fullName, UUID unitId) throws Exception {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("fullName", fullName);
		body.put("unitId", unitId != null ? unitId.toString() : null);
		return jsonMapper.writeValueAsString(body);
	}

	private static MockHttpServletRequestBuilder adminPost(
		String url,
		Cookie cookie,
		String content
	) {
		return post(url)
			.cookie(cookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
			.contentType(MediaType.APPLICATION_JSON)
			.content(content);
	}

	private static MockHttpServletRequestBuilder adminPatch(
		String url,
		Cookie cookie,
		String content
	) {
		return patch(url)
			.cookie(cookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
			.contentType(MediaType.APPLICATION_JSON)
			.content(content);
	}

	private MockHttpServletRequestBuilder withSession(
		MockHttpServletRequestBuilder builder,
		CreatedSession session
	) {
		if (session.clientType() == ClientType.WEB) {
			return builder
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue());
		}
		builder
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
			.header(SessionAuthenticationFilter.CLIENT_HEADER, session.clientType().wireValue());
		if (session.clientType() == ClientType.MOBILE) {
			builder.header("X-App-Version", "0.1.0");
		}
		return builder;
	}

	@Test
	void adminCreatesWebAndAdminAccountsAndRecordsSafeAccountCreatedEvent() throws Exception {
		List<Role> nonUnitRoles = List.of(Role.WARD_OFFICER, Role.WARD_LEADER, Role.ADMIN);
		for (int i = 0; i < nonUnitRoles.size(); i++) {
			Role role = nonUnitRoles.get(i);
			String username = "staff_" + role.name().toLowerCase() + "_" + i;
			String fullName = "Cán bộ " + role.name();

			MvcResult result = mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload(username, fullName, role, null, STAFF_CREDENTIAL)))
				.andExpect(status().isCreated())
				.andExpect(header().exists(HttpHeaders.LOCATION))
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.fullName").value(fullName))
				.andExpect(jsonPath("$.role").value(role.name()))
				.andExpect(jsonPath("$.unitId").value(Matchers.nullValue()))
				.andExpect(jsonPath("$.locked").value(false))
				.andExpect(jsonPath("$.mustChangePassword").value(true))
				.andReturn();

			String responseJson = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
			assertThat(responseJson)
				.doesNotContain(STAFF_CREDENTIAL)
				.doesNotContain("$argon2")
				.doesNotContain("passwordHash")
				.doesNotContain("zaloId");

			JsonNode created = jsonMapper.readTree(responseJson);
			UUID createdId = UUID.fromString(created.path("id").asString());
			assertThat(result.getResponse().getHeader(HttpHeaders.LOCATION))
				.isEqualTo("/api/v1/admin/users/" + createdId);

			assertThat(authProbeSupport.isMustChangePassword(createdId)).isTrue();
			String storedHash = authProbeSupport.getPasswordHash(createdId);
			assertThat(storedHash).startsWith("$argon2id$");
			assertThat(credentialService.matchesPassword(STAFF_CREDENTIAL, storedHash)).isTrue();

			Map<String, Object> historyRow = jdbcTemplate.queryForMap(
				"""
				SELECT scope, actor_type, actor_user_id, payload::text AS payload_text
				FROM history_event
				WHERE event_type = 'ACCOUNT_CREATED'
				  AND payload->>'targetUserId' = ?
				""",
				createdId.toString()
			);
			assertThat(historyRow.get("scope")).isEqualTo("ACCOUNT");
			assertThat(historyRow.get("actor_type")).isEqualTo("USER");
			assertThat(historyRow.get("actor_user_id")).isEqualTo(adminId);
			String payloadText = historyRow.get("payload_text").toString();
			assertThat(payloadText)
				.doesNotContain(STAFF_CREDENTIAL)
				.doesNotContain("$argon2");
			JsonNode payloadNode = jsonMapper.readTree(payloadText);
			assertThat(payloadNode.path("username").asString()).isEqualTo(username);
			assertThat(payloadNode.path("role").asString()).isEqualTo(role.name());
			assertThat(payloadNode.path("unitId").isNull()).isTrue();
			assertThat(payloadNode.path("mustChangePassword").asBoolean()).isTrue();
		}
	}

	@Test
	void adminListsActiveInSystemUnitsSortedAndCreatesTaskAssigneeOnlyForActiveInSystemUnit() throws Exception {
		UUID kthtdtId = findUnitId("KTHTDT");
		UUID externalCaId = findUnitId("CA");
		UUID hiddenTestUnitId = findUnitId("TTCU");

		jdbcTemplate.update("UPDATE unit SET hidden_at = now() WHERE id = ?", hiddenTestUnitId);
		try {
			MvcResult unitsResult = mockMvc.perform(get("/api/v1/admin/units/assignment-options").cookie(adminCookie))
				.andExpect(status().isOk())
				.andReturn();
			JsonNode unitsJson = jsonMapper.readTree(
				unitsResult.getResponse().getContentAsString(StandardCharsets.UTF_8)
			);
			List<String> unitCodes = new ArrayList<>();
			List<String> unitNames = new ArrayList<>();
			for (JsonNode item : unitsJson.path("items")) {
				assertThat(item.path("mode").asString()).isEqualTo("IN_SYSTEM");
				unitCodes.add(item.path("code").asString());
				unitNames.add(item.path("name").asString());
			}
			assertThat(unitCodes)
				.containsExactlyInAnyOrder("KTHTDT", "VHXH", "TYT")
				.doesNotContain("CA", "TTCU");
			assertThat(unitNames).isSorted();

			// Task assignee with active IN_SYSTEM unit succeeds and records unitId in ACCOUNT_CREATED event.
			MvcResult createdAssignee = mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("field.1", "Cán bộ hiện trường 1", Role.TASK_ASSIGNEE, kthtdtId, STAFF_CREDENTIAL)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"))
				.andExpect(jsonPath("$.unitId").value(kthtdtId.toString()))
				.andExpect(jsonPath("$.unitCode").value("KTHTDT"))
				.andReturn();
			UUID assigneeId = UUID.fromString(
				jsonMapper.readTree(createdAssignee.getResponse().getContentAsString(StandardCharsets.UTF_8))
					.path("id")
					.asString()
			);
			String assigneeEventPayload = jdbcTemplate.queryForObject(
				"SELECT payload::text FROM history_event WHERE event_type = 'ACCOUNT_CREATED' AND payload->>'targetUserId' = ?",
				String.class,
				assigneeId.toString()
			);
			assertThat(jsonMapper.readTree(assigneeEventPayload).path("unitId").asString())
				.isEqualTo(kthtdtId.toString());

			// Task assignee missing unitId -> 400 field unitId.
			mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("field.no.unit", "Thiếu đơn vị", Role.TASK_ASSIGNEE, null, STAFF_CREDENTIAL)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));

			// Task assignee with EXTERNAL unit -> 400 field unitId.
			mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("field.ext", "Đơn vị ngoài", Role.TASK_ASSIGNEE, externalCaId, STAFF_CREDENTIAL)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));

			// Task assignee with hidden unit -> 400 field unitId.
			mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("field.hidden", "Đơn vị ẩn", Role.TASK_ASSIGNEE, hiddenTestUnitId, STAFF_CREDENTIAL)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));

			// Non-existent unit UUID -> 400 field unitId.
			mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("field.unknown", "Không tồn tại", Role.TASK_ASSIGNEE, UUID.randomUUID(), STAFF_CREDENTIAL)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));

			// Non-TASK_ASSIGNEE carrying unitId -> 400 field unitId.
			mockMvc.perform(adminPost(
					"/api/v1/admin/users",
					adminCookie,
					createPayload("officer.unit", "Dư đơn vị", Role.WARD_OFFICER, kthtdtId, STAFF_CREDENTIAL)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));
		}
		finally {
			jdbcTemplate.update("UPDATE unit SET hidden_at = NULL WHERE id = ?", hiddenTestUnitId);
		}
	}

	@Test
	void rejectsInvalidCreatePayloadsAndDuplicateUsernamesIncludingConcurrentRace() throws Exception {
		// RESIDENT role rejected with 400.
		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				createPayload("resident.try", "Người dân", Role.RESIDENT, null, STAFF_CREDENTIAL)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("role"));

		// Embedded NUL byte in fullName rejected cleanly with 400 VALIDATION_FAILED (never 500).
		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				createPayload("nul.byte", "Nguyen\u0000Van A", Role.WARD_OFFICER, null, STAFF_CREDENTIAL)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("fullName"));

		// Short password (< 8) rejected with 400.
		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				createPayload("short.pw", "Ngắn MK", Role.WARD_OFFICER, null, "1234567")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("initialPassword"));

		// Missing fields return all 4 required field errors together.
		mockMvc.perform(adminPost("/api/v1/admin/users", adminCookie, "{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[*].field", Matchers.containsInAnyOrder(
				"username", "fullName", "role", "initialPassword"
			)));

		// Duplicate username (case-insensitive) -> 409 ALREADY_EXISTS.
		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				createPayload("DupUser.1", "Trùng 1", Role.WARD_OFFICER, null, STAFF_CREDENTIAL)))
			.andExpect(status().isCreated());

		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				createPayload("dupuser.1", "Trùng 2", Role.WARD_LEADER, null, STAFF_CREDENTIAL)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("ALREADY_EXISTS"))
			.andExpect(jsonPath("$.fields[0].field").value("username"));

		// Concurrent duplicate race: exactly one 201 and one 409 ALREADY_EXISTS.
		ExecutorService pool = Executors.newFixedThreadPool(2);
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch go = new CountDownLatch(1);
		try {
			List<Future<Integer>> futures = new ArrayList<>();
			for (int i = 0; i < 2; i++) {
				String body = createPayload("Race.User", "Race User", Role.WARD_OFFICER, null, STAFF_CREDENTIAL);
				futures.add(pool.submit(() -> {
					ready.countDown();
					ready.await(5, TimeUnit.SECONDS);
					go.await(5, TimeUnit.SECONDS);
					return mockMvc.perform(adminPost("/api/v1/admin/users", adminCookie, body))
						.andReturn()
						.getResponse()
						.getStatus();
				}));
			}
			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			go.countDown();

			List<Integer> statuses = new ArrayList<>();
			for (Future<Integer> future : futures) {
				statuses.add(future.get(15, TimeUnit.SECONDS));
			}
			assertThat(statuses).containsExactlyInAnyOrder(201, 409);
		}
		finally {
			pool.shutdownNow();
		}
	}

	@Test
	void listsFiltersPaginatesGetsUpdatesAndEnforces404AndRbac() throws Exception {
		UUID kthtdtId = findUnitId("KTHTDT");
		UUID vhxhId = findUnitId("VHXH");
		UUID externalCaId = findUnitId("CA");
		UUID hiddenUnitId = findUnitId("TTCU");

		UUID officerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "cb.phuong", "Nguyễn Văn Phường", STAFF_CREDENTIAL, false
		);
		UUID assigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "cb.ktht", "Trần Thị Kỹ Thuật", STAFF_CREDENTIAL, true
		);
		jdbcTemplate.update("UPDATE \"user\" SET unit_id = ? WHERE id = ?", kthtdtId, assigneeId);

		UUID lockedLeaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "ld.khoa", "Lê Văn Khóa", STAFF_CREDENTIAL, false
		);
		authProbeSupport.lockUser(lockedLeaderId, Instant.now());

		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-resident-1");

		// Page 1 and Page 2 deterministic ordering, RESIDENT excluded, no secrets leaked.
		MvcResult page1Result = mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("page", "1")
				.param("pageSize", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.page").value(1))
			.andExpect(jsonPath("$.pageSize").value(2))
			.andExpect(jsonPath("$.total").value(4))
			.andExpect(jsonPath("$.items.length()").value(2))
			.andExpect(jsonPath("$.items[0].username").value("admin.root"))
			.andExpect(jsonPath("$.items[1].username").value("cb.ktht"))
			.andReturn();
		assertThat(page1Result.getResponse().getContentAsString(StandardCharsets.UTF_8))
			.doesNotContain("RESIDENT")
			.doesNotContain("zalo-resident-1")
			.doesNotContain("$argon2");

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("page", "2")
				.param("pageSize", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.page").value(2))
			.andExpect(jsonPath("$.total").value(4))
			.andExpect(jsonPath("$.items.length()").value(2))
			.andExpect(jsonPath("$.items[0].username").value("cb.phuong"))
			.andExpect(jsonPath("$.items[1].username").value("ld.khoa"));

		// Individual filters: unitId alone, role=ADMIN, role=RESIDENT, locked=false, locked=true.
		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("unitId", kthtdtId.toString()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(1))
			.andExpect(jsonPath("$.items[0].id").value(assigneeId.toString()))
			.andExpect(jsonPath("$.items[0].unitCode").value("KTHTDT"));

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("role", "ADMIN"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(1))
			.andExpect(jsonPath("$.items[0].id").value(adminId.toString()));

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("role", "RESIDENT"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(0))
			.andExpect(jsonPath("$.items.length()").value(0));

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("locked", "false"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(3));

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("locked", "true"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(1))
			.andExpect(jsonPath("$.items[0].id").value(lockedLeaderId.toString()))
			.andExpect(jsonPath("$.items[0].locked").value(true));

		// Invalid pagination params (including integer offset overflow) -> 400 VALIDATION_FAILED (never 500).
		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("page", "0")
				.param("pageSize", "0"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[*].field", Matchers.containsInAnyOrder("page", "pageSize")));

		mockMvc.perform(get("/api/v1/admin/users")
				.cookie(adminCookie)
				.param("page", "2147483647")
				.param("pageSize", "100"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("page"));

		// GET /api/v1/admin/users/{id} 200 OK happy path for TASK_ASSIGNEE and WARD_OFFICER.
		MvcResult getAssigneeResult = mockMvc.perform(get("/api/v1/admin/users/" + assigneeId).cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(assigneeId.toString()))
			.andExpect(jsonPath("$.username").value("cb.ktht"))
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"))
			.andExpect(jsonPath("$.unitId").value(kthtdtId.toString()))
			.andExpect(jsonPath("$.unitCode").value("KTHTDT"))
			.andExpect(jsonPath("$.mustChangePassword").value(true))
			.andExpect(jsonPath("$.locked").value(false))
			.andReturn();
		assertThat(getAssigneeResult.getResponse().getContentAsString(StandardCharsets.UTF_8))
			.doesNotContain("$argon2")
			.doesNotContain("passwordHash")
			.doesNotContain("zaloId");

		// GET and PATCH unknown or RESIDENT id -> 404.
		UUID unknownId = UUID.randomUUID();
		for (UUID notFoundId : List.of(unknownId, residentId)) {
			mockMvc.perform(get("/api/v1/admin/users/" + notFoundId).cookie(adminCookie))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

			mockMvc.perform(adminPatch("/api/v1/admin/users/" + notFoundId, adminCookie, updatePayload("Tên mới", null)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
		}

		// PATCH updates WARD_OFFICER trimmed fullName (unitId=null) and persists it + ACCOUNT_UPDATED history.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				updatePayload("  Nguyễn Văn Sửa Tên  ", null)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(officerId.toString()))
			.andExpect(jsonPath("$.fullName").value("Nguyễn Văn Sửa Tên"))
			.andExpect(jsonPath("$.unitId").value(Matchers.nullValue()))
			.andExpect(jsonPath("$.locked").value(false))
			.andExpect(jsonPath("$.mustChangePassword").value(false));

		Map<String, Object> officerUpdateEvent = jdbcTemplate.queryForMap(
			"""
			SELECT scope, actor_type, actor_user_id, payload::text AS payload_text
			FROM history_event
			WHERE event_type = 'ACCOUNT_UPDATED'
			  AND payload->>'targetUserId' = ?
			""",
			officerId.toString()
		);
		assertThat(officerUpdateEvent.get("scope")).isEqualTo("ACCOUNT");
		assertThat(officerUpdateEvent.get("actor_type")).isEqualTo("USER");
		assertThat(officerUpdateEvent.get("actor_user_id")).isEqualTo(adminId);
		JsonNode officerUpdatePayload = jsonMapper.readTree(officerUpdateEvent.get("payload_text").toString());
		assertThat(officerUpdatePayload.path("previousFullName").asString()).isEqualTo("Nguyễn Văn Phường");
		assertThat(officerUpdatePayload.path("newFullName").asString()).isEqualTo("Nguyễn Văn Sửa Tên");
		assertThat(officerUpdatePayload.path("previousUnitId").isNull()).isTrue();
		assertThat(officerUpdatePayload.path("newUnitId").isNull()).isTrue();

		// PATCH updates TASK_ASSIGNEE fullName + unit KTHTDT -> VHXH and persists across GET + ACCOUNT_UPDATED history.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				updatePayload("Trần Thị Đã Sửa", vhxhId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(assigneeId.toString()))
			.andExpect(jsonPath("$.username").value("cb.ktht"))
			.andExpect(jsonPath("$.fullName").value("Trần Thị Đã Sửa"))
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"))
			.andExpect(jsonPath("$.unitId").value(vhxhId.toString()))
			.andExpect(jsonPath("$.unitCode").value("VHXH"))
			.andExpect(jsonPath("$.mustChangePassword").value(true));

		mockMvc.perform(get("/api/v1/admin/users/" + assigneeId).cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Thị Đã Sửa"))
			.andExpect(jsonPath("$.unitId").value(vhxhId.toString()));

		String assigneeUpdatePayloadText = jdbcTemplate.queryForObject(
			"""
			SELECT payload::text
			FROM history_event
			WHERE event_type = 'ACCOUNT_UPDATED'
			  AND payload->>'targetUserId' = ?
			ORDER BY occurred_at DESC
			LIMIT 1
			""",
			String.class,
			assigneeId.toString()
		);
		JsonNode assigneeUpdatePayload = jsonMapper.readTree(assigneeUpdatePayloadText);
		assertThat(assigneeUpdatePayload.path("previousFullName").asString()).isEqualTo("Trần Thị Kỹ Thuật");
		assertThat(assigneeUpdatePayload.path("newFullName").asString()).isEqualTo("Trần Thị Đã Sửa");
		assertThat(assigneeUpdatePayload.path("previousUnitId").asString()).isEqualTo(kthtdtId.toString());
		assertThat(assigneeUpdatePayload.path("newUnitId").asString()).isEqualTo(vhxhId.toString());

		// No-op PATCH (TASK_ASSIGNEE and WARD_OFFICER) returns current state without appending duplicate ACCOUNT_UPDATED event.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				updatePayload("  Trần Thị Đã Sửa  ", vhxhId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Thị Đã Sửa"))
			.andExpect(jsonPath("$.unitId").value(vhxhId.toString()))
			.andExpect(jsonPath("$.unitCode").value("VHXH"))
			.andExpect(jsonPath("$.mustChangePassword").value(true));
		Integer assigneeUpdateCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM history_event WHERE event_type = 'ACCOUNT_UPDATED' AND payload->>'targetUserId' = ?",
			Integer.class,
			assigneeId.toString()
		);
		assertThat(assigneeUpdateCount).isEqualTo(1);

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				updatePayload("Nguyễn Văn Sửa Tên", null)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Nguyễn Văn Sửa Tên"))
			.andExpect(jsonPath("$.unitId").value(Matchers.nullValue()));
		Integer officerUpdateCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM history_event WHERE event_type = 'ACCOUNT_UPDATED' AND payload->>'targetUserId' = ?",
			Integer.class,
			officerId.toString()
		);
		assertThat(officerUpdateCount).isEqualTo(1);

		// TASK_ASSIGNEE whose current unit was hidden can edit fullName while keeping the same hidden unitId,
		// can reassign to an active IN_SYSTEM unit, while another TASK_ASSIGNEE still cannot switch TO a hidden unit.
		UUID hiddenAssigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "cb.hiddenunit", "Cán bộ Đơn vị Ẩn", STAFF_CREDENTIAL, false
		);
		jdbcTemplate.update("UPDATE \"user\" SET unit_id = ? WHERE id = ?", hiddenUnitId, hiddenAssigneeId);
		jdbcTemplate.update("UPDATE unit SET hidden_at = now() WHERE id = ?", hiddenUnitId);
		try {
			mockMvc.perform(adminPatch(
					"/api/v1/admin/users/" + hiddenAssigneeId,
					adminCookie,
					updatePayload("Cán bộ Đơn vị Ẩn Đã Sửa", hiddenUnitId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Cán bộ Đơn vị Ẩn Đã Sửa"))
				.andExpect(jsonPath("$.unitId").value(hiddenUnitId.toString()))
				.andExpect(jsonPath("$.unitCode").value("TTCU"));

			String keepHiddenPayloadText = jdbcTemplate.queryForObject(
				"""
				SELECT payload::text
				FROM history_event
				WHERE event_type = 'ACCOUNT_UPDATED'
				  AND payload->>'targetUserId' = ?
				""",
				String.class,
				hiddenAssigneeId.toString()
			);
			JsonNode keepHiddenPayload = jsonMapper.readTree(keepHiddenPayloadText);
			assertThat(keepHiddenPayload.path("previousFullName").asString()).isEqualTo("Cán bộ Đơn vị Ẩn");
			assertThat(keepHiddenPayload.path("newFullName").asString()).isEqualTo("Cán bộ Đơn vị Ẩn Đã Sửa");
			assertThat(keepHiddenPayload.path("previousUnitId").asString()).isEqualTo(hiddenUnitId.toString());
			assertThat(keepHiddenPayload.path("newUnitId").asString()).isEqualTo(hiddenUnitId.toString());

			// Switching another TASK_ASSIGNEE TO hidden unit is still rejected.
			mockMvc.perform(adminPatch(
					"/api/v1/admin/users/" + assigneeId,
					adminCookie,
					updatePayload("Trần Thị Đã Sửa", hiddenUnitId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("unitId"));

			// Reassigning from hidden unit to active IN_SYSTEM unit succeeds and records previous/new unitId.
			mockMvc.perform(adminPatch(
					"/api/v1/admin/users/" + hiddenAssigneeId,
					adminCookie,
					updatePayload("Cán bộ Đơn vị Ẩn Đã Sửa", vhxhId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.unitId").value(vhxhId.toString()))
				.andExpect(jsonPath("$.unitCode").value("VHXH"));

			Integer hiddenAssigneeEvents = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE event_type = 'ACCOUNT_UPDATED' AND payload->>'targetUserId' = ?",
				Integer.class,
				hiddenAssigneeId.toString()
			);
			assertThat(hiddenAssigneeEvents).isEqualTo(2);

			String reassignPayloadText = jdbcTemplate.queryForObject(
				"""
				SELECT payload::text
				FROM history_event
				WHERE event_type = 'ACCOUNT_UPDATED'
				  AND payload->>'targetUserId' = ?
				ORDER BY occurred_at DESC
				LIMIT 1
				""",
				String.class,
				hiddenAssigneeId.toString()
			);
			JsonNode reassignPayload = jsonMapper.readTree(reassignPayloadText);
			assertThat(reassignPayload.path("previousFullName").asString()).isEqualTo("Cán bộ Đơn vị Ẩn Đã Sửa");
			assertThat(reassignPayload.path("newFullName").asString()).isEqualTo("Cán bộ Đơn vị Ẩn Đã Sửa");
			assertThat(reassignPayload.path("previousUnitId").asString()).isEqualTo(hiddenUnitId.toString());
			assertThat(reassignPayload.path("newUnitId").asString()).isEqualTo(vhxhId.toString());
		}
		finally {
			jdbcTemplate.update("UPDATE unit SET hidden_at = NULL WHERE id = ?", hiddenUnitId);
		}

		// PATCH negative validations: blank fullName, NUL byte fullName, null/unknown/external unit, disallowed role/username.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				updatePayload("   ", null)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("fullName"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				updatePayload("Tên\u0000lỗi", null)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("fullName"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				updatePayload("Trần Thị Đã Sửa", UUID.randomUUID())))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("unitId"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				updatePayload("Trần Thị Đã Sửa", null)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("unitId"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":\"Sửa tên\",\"role\":\"ADMIN\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":\"Sửa tên\",\"username\":\"hack.user\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

		// Self-service profile fields cannot be modified via PATCH /admin/users/{id}.
		for (String forbiddenJson : List.of(
			"{\"fullName\":\"Sửa tên\",\"yearOfBirth\":1990}",
			"{\"fullName\":\"Sửa tên\",\"phone\":\"0901234567\"}",
			"{\"fullName\":\"Sửa tên\",\"email\":\"a@b.vn\"}",
			"{\"fullName\":\"Sửa tên\",\"avatarUrl\":\"/api/v1/files/x\"}"
		)) {
			mockMvc.perform(adminPatch("/api/v1/admin/users/" + officerId, adminCookie, forbiddenJson))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
		}

		// Position create/update validation, omitted-field preservation, and read-only self-profile fields returned on AdminUserResponse.
		MvcResult createdWithPos = mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				adminCookie,
				"{\"username\":\"pos.staff\",\"fullName\":\"Có Chức Vụ\",\"role\":\"WARD_OFFICER\",\"unitId\":null,\"position\":\"  Chuyên viên 1  \",\"initialPassword\":\"" + STAFF_CREDENTIAL + "\"}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.position").value("Chuyên viên 1"))
			.andReturn();
		UUID posStaffId = UUID.fromString(
			jsonMapper.readTree(createdWithPos.getResponse().getContentAsString(StandardCharsets.UTF_8))
				.path("id").asString()
		);
		String createdPosPayload = jdbcTemplate.queryForObject(
			"SELECT payload::text FROM history_event WHERE event_type = 'ACCOUNT_CREATED' AND payload->>'targetUserId' = ?",
			String.class,
			posStaffId.toString()
		);
		assertThat(jsonMapper.readTree(createdPosPayload).path("position").asString()).isEqualTo("Chuyên viên 1");

		// Omitting position preserves existing value; explicit null clears it.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + posStaffId,
				adminCookie,
				"{\"fullName\":\"Có Chức Vụ Sửa\",\"unitId\":null}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.position").value("Chuyên viên 1"));
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + posStaffId,
				adminCookie,
				"{\"fullName\":\"Có Chức Vụ Sửa\",\"unitId\":null,\"position\":null}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.position").value(Matchers.nullValue()));

		// Non-null self-service profile fields appear read-only on GET list, GET detail, and PATCH response.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":\"Nguyễn Văn Sửa Tên\",\"unitId\":null,\"position\":\"  Chánh Văn phòng  \"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.position").value("Chánh Văn phòng"));
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Cookie officerCookie = new Cookie(authProperties.cookieName(), officerSession.rawToken());
		mockMvc.perform(patch("/api/v1/me")
				.cookie(officerCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Nguyễn Văn Sửa Tên\",\"yearOfBirth\":1988,\"phone\":\"0901234567\",\"email\":\"o@hoaxuan.gov.vn\"}"))
			.andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/admin/users/" + officerId).cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.yearOfBirth").value(1988))
			.andExpect(jsonPath("$.phone").value("0901234567"))
			.andExpect(jsonPath("$.email").value("o@hoaxuan.gov.vn"))
			.andExpect(jsonPath("$.avatarUrl").value(Matchers.nullValue()));
		mockMvc.perform(get("/api/v1/admin/users").cookie(adminCookie).param("role", "WARD_OFFICER"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[?(@.id=='" + officerId + "')].phone").value(Matchers.contains("0901234567")));
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":\"Nguyễn Văn Sửa Tên\",\"unitId\":null,\"position\":\"Phó Chánh Văn phòng\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.position").value("Phó Chánh Văn phòng"))
			.andExpect(jsonPath("$.yearOfBirth").value(1988))
			.andExpect(jsonPath("$.phone").value("0901234567"))
			.andExpect(jsonPath("$.email").value("o@hoaxuan.gov.vn"));

		// Omitting fullName and unitId updates position only without overwriting officer's latest fullName.
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"position\":\"Chuyên viên tổng hợp\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Nguyễn Văn Sửa Tên"))
			.andExpect(jsonPath("$.position").value("Chuyên viên tổng hợp"))
			.andExpect(jsonPath("$.unitId").value(Matchers.nullValue()));
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				"{\"position\":\"Trưởng nhóm\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Thị Đã Sửa"))
			.andExpect(jsonPath("$.unitId").value(vhxhId.toString()))
			.andExpect(jsonPath("$.position").value("Trưởng nhóm"));
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":null}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("fullName"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				"{\"fullName\":\"Nguyễn Văn Sửa Tên\",\"unitId\":null,\"position\":\"" + "P".repeat(121) + "\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("position"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + assigneeId,
				adminCookie,
				updatePayload("Trần Thị Đã Sửa", externalCaId)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("unitId"));

		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				adminCookie,
				updatePayload("Nguyễn Văn Phường", kthtdtId)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("unitId"));

		// RBAC: non-admin roles receive 403 across all /admin/users and /admin/units routes.
		UUID unlockedLeaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "ld.active", "Lãnh đạo mở", STAFF_CREDENTIAL, false
		);
		List<CreatedSession> nonAdminSessions = List.of(
			authProbeSupport.createSession(officerId, Role.WARD_OFFICER),
			authProbeSupport.createSession(unlockedLeaderId, Role.WARD_LEADER),
			authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE),
			authProbeSupport.createSession(residentId, Role.RESIDENT)
		);

		for (CreatedSession callerSession : nonAdminSessions) {
			mockMvc.perform(withSession(get("/api/v1/admin/users"), callerSession))
				.andExpect(status().isForbidden());
			mockMvc.perform(withSession(get("/api/v1/admin/users/" + officerId), callerSession))
				.andExpect(status().isForbidden());
			mockMvc.perform(withSession(post("/api/v1/admin/users"), callerSession)
					.contentType(MediaType.APPLICATION_JSON)
					.content(createPayload("unauth.1", "Test", Role.WARD_OFFICER, null, STAFF_CREDENTIAL)))
				.andExpect(status().isForbidden());
			mockMvc.perform(withSession(patch("/api/v1/admin/users/" + officerId), callerSession)
					.contentType(MediaType.APPLICATION_JSON)
					.content(updatePayload("Test", null)))
				.andExpect(status().isForbidden());
			mockMvc.perform(withSession(get("/api/v1/admin/units"), callerSession))
				.andExpect(status().isForbidden());
		}

		// Unauthenticated -> 401.
		mockMvc.perform(get("/api/v1/admin/users"))
			.andExpect(status().isUnauthorized());

		// Admin with mustChangePassword=true -> 403 PASSWORD_CHANGE_REQUIRED across endpoints.
		UUID forcedChangeAdminId = authProbeSupport.insertStaffUser(
			Role.ADMIN, "admin.mustchange", "Admin Đổi MK", STAFF_CREDENTIAL, true
		);
		CreatedSession forcedSession = authProbeSupport.createSession(forcedChangeAdminId, Role.ADMIN);
		Cookie forcedCookie = new Cookie(authProperties.cookieName(), forcedSession.rawToken());
		mockMvc.perform(get("/api/v1/admin/users").cookie(forcedCookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
		mockMvc.perform(adminPost(
				"/api/v1/admin/users",
				forcedCookie,
				createPayload("blocked.create", "Blocked", Role.WARD_OFFICER, null, STAFF_CREDENTIAL)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
		mockMvc.perform(adminPatch(
				"/api/v1/admin/users/" + officerId,
				forcedCookie,
				updatePayload("Blocked", null)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
		mockMvc.perform(get("/api/v1/admin/units").cookie(forcedCookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
	}
}
