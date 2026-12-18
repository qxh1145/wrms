package com.cfrms.api.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class AdminUnitsManagementIT {

	private static final String ADMIN_PASSWORD = "test-only-admin-units-fixture";
	private static final String STAFF_PASSWORD = "test-only-unit-staff-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JsonMapper jsonMapper;

	private UUID adminId;
	private Cookie adminCookie;

	@BeforeEach
	void setUp() {
		authProbeSupport.cleanAuthTables();
		adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.units." + UUID.randomUUID(),
			"Quản trị viên",
			ADMIN_PASSWORD,
			false
		);
		CreatedSession session = authProbeSupport.createSession(adminId, Role.ADMIN);
		adminCookie = new Cookie(authProperties.cookieName(), session.rawToken());
	}

	@AfterEach
	void tearDown() {
		authProbeSupport.cleanAuthTables();
		jdbcTemplate.update("DELETE FROM unit WHERE code LIKE 'IT_%'");
	}

	@Test
	void listsEveryUnitWithHiddenStateAndBothAssigneeCounts() throws Exception {
		UUID unitId = findUnitId("KTHTDT");
		UUID activeAssignee = insertAssignee(unitId, "active");
		UUID lockedAssignee = insertAssignee(unitId, "locked");
		authProbeSupport.lockUser(lockedAssignee, Instant.now());

		UUID hiddenUnitId = findUnitId("TTCU");
		jdbcTemplate.update("UPDATE unit SET hidden_at = now() WHERE id = ?", hiddenUnitId);
		try {
			JsonNode body = jsonMapper.readTree(mockMvc.perform(get("/api/v1/admin/units").cookie(adminCookie))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString());
			assertThat(body.path("items").size()).isGreaterThanOrEqualTo(5);

			JsonNode assignedUnit = itemByCode(body, "KTHTDT");
			assertThat(assignedUnit.path("assigneeCount").asLong()).isEqualTo(2);
			assertThat(assignedUnit.path("unlockedAssigneeCount").asLong()).isEqualTo(1);
			assertThat(assignedUnit.path("hiddenAt").isNull()).isTrue();

			JsonNode hiddenUnit = itemByCode(body, "TTCU");
			assertThat(hiddenUnit.path("hiddenAt").isTextual()).isTrue();
			assertThat(activeAssignee).isNotEqualTo(lockedAssignee);
		}
		finally {
			jdbcTemplate.update("UPDATE unit SET hidden_at = NULL WHERE id = ?", hiddenUnitId);
		}
	}

	@Test
	void createsUnitsAndValidatesRequiredAndEnumeratedFieldsWithConflictCode() throws Exception {
		String code = newUnitCode();
		mockMvc.perform(webPost("/api/v1/admin/units", createPayload(code, "Đơn vị kiểm thử")))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"));

		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM unit WHERE code = ? AND name = ? AND unit_type = ? AND mode = ?",
			Integer.class,
			code,
			"Đơn vị kiểm thử",
			"SPECIALIZED_DEPARTMENT",
			"IN_SYSTEM"
		)).isEqualTo(1);

		mockMvc.perform(webPost("/api/v1/admin/units", createPayload(code, "Đơn vị trùng")))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("ALREADY_EXISTS"))
			.andExpect(jsonPath("$.fields[0].field").value("code"));

		Map<String, Object> invalid = new LinkedHashMap<>();
		invalid.put("code", " ");
		invalid.put("name", "");
		invalid.put("unitType", "NOT_A_UNIT_TYPE");
		invalid.put("mode", "NOT_A_MODE");
		JsonNode error = jsonMapper.readTree(mockMvc.perform(webPost(
				"/api/v1/admin/units",
				jsonMapper.writeValueAsString(invalid)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andReturn()
			.getResponse()
			.getContentAsString());
		assertThat(fieldNames(error)).containsExactlyInAnyOrder("code", "name", "unitType", "mode");
	}

	@Test
	void updatesMutableFieldsRejectsCodeChangesAndBlocksExternalModeForUnlockedAssignees() throws Exception {
		UUID unitId = createUnit("Cán bộ phòng ban thuộc đơn vị");
		UUID activeAssignee = insertAssignee(unitId, "active");
		UUID lockedAssignee = insertAssignee(unitId, "locked");
		authProbeSupport.lockUser(lockedAssignee, Instant.now());

		mockMvc.perform(webPatch(
				"/api/v1/admin/units/" + unitId,
				"{\"name\":\"Tên mới\",\"unitType\":\"PUBLIC_SERVICE_UNIT\"}"))
			.andExpect(status().isNoContent());
		assertThat(jdbcTemplate.queryForObject("SELECT name FROM unit WHERE id = ?", String.class, unitId))
			.isEqualTo("Tên mới");
		assertThat(jdbcTemplate.queryForObject("SELECT unit_type FROM unit WHERE id = ?", String.class, unitId))
			.isEqualTo("PUBLIC_SERVICE_UNIT");

		mockMvc.perform(webPatch(
				"/api/v1/admin/units/" + unitId,
				"{\"mode\":\"EXTERNAL\"}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("UNIT_HAS_ASSIGNEES"));
		assertThat(jdbcTemplate.queryForObject("SELECT mode FROM unit WHERE id = ?", String.class, unitId))
			.isEqualTo("IN_SYSTEM");

		mockMvc.perform(webPatch(
				"/api/v1/admin/units/" + unitId,
				"{\"code\":\"CHANGED\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields[0].field").value("code"));

		authProbeSupport.lockUser(activeAssignee, Instant.now());
		mockMvc.perform(webPatch(
				"/api/v1/admin/units/" + unitId,
				"{\"mode\":\"EXTERNAL\"}"))
			.andExpect(status().isNoContent());
		assertThat(jdbcTemplate.queryForObject("SELECT mode FROM unit WHERE id = ?", String.class, unitId))
			.isEqualTo("EXTERNAL");
	}

	@Test
	void detailsHideAndUnhidePreserveUnitHistoryAndRejectInvalidStates() throws Exception {
		UUID unitId = createUnit("Đơn vị có cán bộ");
		UUID assigneeId = insertAssignee(unitId, "detail");
		authProbeSupport.lockUser(assigneeId, Instant.now());
		String expectedUsername = jdbcTemplate.queryForObject(
			"SELECT username FROM \"user\" WHERE id = ?",
			String.class,
			assigneeId
		);

		mockMvc.perform(get("/api/v1/admin/units/" + unitId).cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Đơn vị có cán bộ"))
			.andExpect(jsonPath("$.assignees.length()").value(1))
			.andExpect(jsonPath("$.assignees[0].fullName").value("Cán bộ detail"))
			.andExpect(jsonPath("$.assignees[0].username").value(expectedUsername))
			.andExpect(jsonPath("$.assignees[0].locked").value(true));

		mockMvc.perform(webPatch(
				"/api/v1/admin/units/" + unitId,
				"{\"name\":\"Tên đã sửa\"}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/hide", "{}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));

		mockMvc.perform(get("/api/v1/admin/units/" + unitId).cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Tên đã sửa"))
			.andExpect(jsonPath("$.hiddenAt").isNotEmpty());

		mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/unhide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/unhide", "{}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));
		mockMvc.perform(get("/api/v1/admin/units/" + UUID.randomUUID()).cookie(adminCookie))
			.andExpect(status().isNotFound());

		List<Map<String, Object>> events = jdbcTemplate.queryForList(
			"""
			SELECT scope, actor_type, actor_user_id, event_type, payload ->> 'action' AS action, occurred_at
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'UNIT_CONFIG_CHANGED' AND payload ->> 'unitId' = ?
			ORDER BY occurred_at
			""",
			unitId.toString()
		);
		assertThat(events).hasSize(4);
		assertThat(events).extracting(row -> row.get("action"))
			.containsExactlyInAnyOrder("CREATED", "UPDATED", "HIDDEN", "UNHIDDEN");
		assertThat(events).allSatisfy(event -> {
			assertThat(event.get("actor_type")).isEqualTo("USER");
			assertThat(event.get("actor_user_id").toString()).isEqualTo(adminId.toString());
			assertThat(event.get("occurred_at")).isNotNull();
		});
	}

	@Test
	void nonAdminsAreForbiddenAndThereIsNoDeleteRoute() throws Exception {
		UUID unitId = findUnitId("KTHTDT");
		for (Role role : List.of(Role.WARD_OFFICER, Role.WARD_LEADER, Role.TASK_ASSIGNEE)) {
			UUID userId = authProbeSupport.insertStaffUser(
				role,
				"not.admin." + role.name().toLowerCase() + "." + UUID.randomUUID(),
				"Không phải Admin",
				STAFF_PASSWORD,
				false
			);
			Cookie cookie = new Cookie(
				authProperties.cookieName(),
				authProbeSupport.createSession(userId, role).rawToken()
			);

			mockMvc.perform(get("/api/v1/admin/units").cookie(cookie)).andExpect(status().isForbidden());
			mockMvc.perform(get("/api/v1/admin/units/" + unitId).cookie(cookie)).andExpect(status().isForbidden());
			mockMvc.perform(webPost("/api/v1/admin/units", createPayload(newUnitCode(), "Không được tạo"), cookie))
				.andExpect(status().isForbidden());
			mockMvc.perform(webPatch("/api/v1/admin/units/" + unitId, "{\"name\":\"Không được sửa\"}", cookie))
				.andExpect(status().isForbidden());
			mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/hide", "{}", cookie))
				.andExpect(status().isForbidden());
			mockMvc.perform(webPost("/api/v1/admin/units/" + unitId + "/unhide", "{}", cookie))
				.andExpect(status().isForbidden());
		}

		mockMvc.perform(delete("/api/v1/admin/units/" + unitId)
				.cookie(adminCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isMethodNotAllowed());
	}

	private UUID createUnit(String name) throws Exception {
		String code = newUnitCode();
		mockMvc.perform(webPost("/api/v1/admin/units", createPayload(code, name)))
			.andExpect(status().isCreated());
		return findUnitId(code);
	}

	private UUID insertAssignee(UUID unitId, String suffix) {
		UUID userId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE,
			"unit." + suffix + "." + UUID.randomUUID(),
			"Cán bộ " + suffix,
			STAFF_PASSWORD,
			false
		);
		jdbcTemplate.update("UPDATE \"user\" SET unit_id = ? WHERE id = ?", unitId, userId);
		return userId;
	}

	private UUID findUnitId(String code) {
		return jdbcTemplate.queryForObject("SELECT id FROM unit WHERE code = ?", UUID.class, code);
	}

	private String createPayload(String code, String name) throws Exception {
		return jsonMapper.writeValueAsString(Map.of(
			"code", code,
			"name", name,
			"unitType", "SPECIALIZED_DEPARTMENT",
			"mode", "IN_SYSTEM"
		));
	}

	private String newUnitCode() {
		return "IT_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
	}

	private JsonNode itemByCode(JsonNode response, String code) {
		for (JsonNode item : response.path("items")) {
			if (code.equals(item.path("code").asString())) {
				return item;
			}
		}
		throw new AssertionError("Unit code not found: " + code);
	}

	private List<String> fieldNames(JsonNode error) {
		java.util.ArrayList<String> names = new java.util.ArrayList<>();
		for (JsonNode field : error.path("fields")) {
			names.add(field.path("field").asString());
		}
		return names;
	}

	private MockHttpServletRequestBuilder webPost(String path, String body) {
		return webPost(path, body, adminCookie);
	}

	private MockHttpServletRequestBuilder webPost(String path, String body, Cookie cookie) {
		return post(path)
			.cookie(cookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private MockHttpServletRequestBuilder webPatch(String path, String body) {
		return webPatch(path, body, adminCookie);
	}

	private MockHttpServletRequestBuilder webPatch(String path, String body, Cookie cookie) {
		return patch(path)
			.cookie(cookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}
}
