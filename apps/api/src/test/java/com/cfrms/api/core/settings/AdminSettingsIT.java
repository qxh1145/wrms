package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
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
class AdminSettingsIT {

	private static final String ADMIN_PASSWORD = "test-only-admin-settings-fixture";
	private static final String STAFF_PASSWORD = "test-only-staff-settings-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private SettingsService settingsService;

	@Autowired
	private JsonMapper jsonMapper;

	private UUID adminId;
	private Cookie adminCookie;
	private Map<SettingKey, String> baselineSettings;

	@BeforeEach
	void setUp() {
		authProbeSupport.cleanAuthTables();
		baselineSettings = settingsService.snapshot();
		adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.settings." + UUID.randomUUID(),
			"Quản trị viên",
			ADMIN_PASSWORD,
			false
		);
		CreatedSession session = authProbeSupport.createSession(adminId, Role.ADMIN);
		adminCookie = new Cookie(authProperties.cookieName(), session.rawToken());
	}

	@AfterEach
	void restoreSettings() {
		if (baselineSettings != null) {
			for (Map.Entry<SettingKey, String> entry : baselineSettings.entrySet()) {
				jdbcTemplate.update(
					"UPDATE setting SET value = ? WHERE key = ?",
					entry.getValue(),
					entry.getKey().key()
				);
			}
		}
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void enforcesAuthenticationAdminRolePasswordChangeAndClientHeader() throws Exception {
		mockMvc.perform(get("/api/v1/admin/settings"))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(patch("/api/v1/admin/settings/" + SettingKey.MAX_PHOTOS_PER_REPORT.key())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"value\":\"6\"}"))
			.andExpect(status().isUnauthorized());

		for (Role role : List.of(Role.WARD_OFFICER, Role.WARD_LEADER, Role.TASK_ASSIGNEE, Role.RESIDENT)) {
			UUID userId = role == Role.RESIDENT
				? authProbeSupport.insertUser(Role.RESIDENT, "zalo-settings-" + UUID.randomUUID())
				: authProbeSupport.insertStaffUser(
					role,
					"not.admin." + role.name().toLowerCase() + "." + UUID.randomUUID(),
					"Không phải Admin",
					STAFF_PASSWORD,
					false
				);
			CreatedSession session = authProbeSupport.createSession(userId, role);
			MockHttpServletRequestBuilder getReq = get("/api/v1/admin/settings");
			MockHttpServletRequestBuilder patchReq = patch("/api/v1/admin/settings/" + SettingKey.MAX_PHOTOS_PER_REPORT.key())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"value\":\"6\"}");
			if (role.expectedClientType() == ClientType.WEB) {
				Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());
				getReq.cookie(cookie);
				patchReq.cookie(cookie).header(SessionAuthenticationFilter.CLIENT_HEADER, "web");
			}
			else {
				getReq.header("Authorization", "Bearer " + session.rawToken())
					.header(SessionAuthenticationFilter.CLIENT_HEADER, role.expectedClientType().wireValue());
				patchReq.header("Authorization", "Bearer " + session.rawToken())
					.header(SessionAuthenticationFilter.CLIENT_HEADER, role.expectedClientType().wireValue());
				if (role.expectedClientType() == ClientType.MOBILE) {
					String appVersion = settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);
					getReq.header("X-App-Version", appVersion);
					patchReq.header("X-App-Version", appVersion);
				}
			}
			mockMvc.perform(getReq).andExpect(status().isForbidden());
			mockMvc.perform(patchReq).andExpect(status().isForbidden());
		}

		UUID pendingAdminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"pending.admin." + UUID.randomUUID(),
			"Admin chờ đổi mật khẩu",
			ADMIN_PASSWORD,
			true
		);
		Cookie pendingCookie = new Cookie(
			authProperties.cookieName(),
			authProbeSupport.createSession(pendingAdminId, Role.ADMIN).rawToken()
		);
		mockMvc.perform(get("/api/v1/admin/settings").cookie(pendingCookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
		mockMvc.perform(webPatch("/api/v1/admin/settings/" + SettingKey.MAX_PHOTOS_PER_REPORT.key(), "{\"value\":\"6\"}", pendingCookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(patch("/api/v1/admin/settings/" + SettingKey.MAX_PHOTOS_PER_REPORT.key())
				.cookie(adminCookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"value\":\"6\"}"))
			.andExpect(status().isForbidden());
	}

	@Test
	void listsAllSettingKeysWithoutSecretsAndExposesUpdatedValues() throws Exception {
		String responseBody = mockMvc.perform(get("/api/v1/admin/settings").cookie(adminCookie))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(responseBody)
			.doesNotContain("signingSecret")
			.doesNotContain("password");

		JsonNode root = jsonMapper.readTree(responseBody);
		JsonNode items = root.path("items");
		assertThat(items.size()).isEqualTo(SettingKey.values().length);
		for (SettingKey key : SettingKey.values()) {
			JsonNode item = findItem(items, key.key());
			assertThat(item.path("valueType").asString()).isEqualTo(key.valueType().name());
			assertThat(item.path("value").isString()).isTrue();
			assertThat(Instant.parse(item.path("updatedAt").asString())).isNotNull();
		}

		String oldPhotos = baselineSettings.get(SettingKey.MAX_PHOTOS_PER_REPORT);
		String oldVersion = baselineSettings.get(SettingKey.CONSENT_VERSION);
		int eventsBefore = countConfigChangeEvents();

		mockMvc.perform(webPatch(
				"/api/v1/admin/settings/" + SettingKey.MAX_PHOTOS_PER_REPORT.key(),
				"{\"value\":\"8\"}"
			))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.key").value(SettingKey.MAX_PHOTOS_PER_REPORT.key()))
			.andExpect(jsonPath("$.valueType").value("INTEGER"))
			.andExpect(jsonPath("$.value").value("8"))
			.andExpect(jsonPath("$.updatedAt").isString());

		JsonNode afterGet = jsonMapper.readTree(mockMvc.perform(get("/api/v1/admin/settings").cookie(adminCookie))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString());
		assertThat(findItem(afterGet.path("items"), SettingKey.MAX_PHOTOS_PER_REPORT.key()).path("value").asString())
			.isEqualTo("8");
		assertThat(findItem(afterGet.path("items"), SettingKey.CONSENT_VERSION.key()).path("value").asString())
			.isEqualTo(oldVersion);

		mockMvc.perform(get("/api/v1/config").cookie(adminCookie))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.maxPhotosPerReport").value(8));

		assertThat(countConfigChangeEvents()).isEqualTo(eventsBefore + 1);
		Map<String, Object> event = latestConfigChangeEvent();
		assertThat(event.get("scope")).isEqualTo("CONFIG");
		assertThat(event.get("actor_type")).isEqualTo("USER");
		assertThat(event.get("actor_user_id").toString()).isEqualTo(adminId.toString());
		JsonNode payload = jsonMapper.readTree(event.get("payload_text").toString());
		assertThat(payload.path("key").asString()).isEqualTo(SettingKey.MAX_PHOTOS_PER_REPORT.key());
		assertThat(payload.path("oldValue").asString()).isEqualTo(oldPhotos);
		assertThat(payload.path("newValue").asString()).isEqualTo("8");
		assertThat(payload.path("consentVersion").isNull()).isTrue();
	}

	@Test
	void rejectsInvalidFormatsUnknownKeyAndOverlapWithoutMutatingDatabase() throws Exception {
		int eventsBefore = countConfigChangeEvents();

		mockMvc.perform(webPatch("/api/v1/admin/settings/unknown_key", "{\"value\":\"1\"}"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		List<Map.Entry<SettingKey, String>> invalidInputs = List.of(
			Map.entry(SettingKey.MAX_PHOTOS_PER_REPORT, "0"),
			Map.entry(SettingKey.MAX_PHOTOS_PER_REPORT, "-3"),
			Map.entry(SettingKey.MAX_PHOTOS_PER_REPORT, "51"),
			Map.entry(SettingKey.MAX_PHOTOS_PER_REPORT, "abc"),
			Map.entry(SettingKey.MAX_UPLOAD_SIZE_MB, "26"),
			Map.entry(SettingKey.SIGNED_URL_TTL_SECONDS, "3601"),
			Map.entry(SettingKey.REVEAL_SIGNED_URL_TTL_SECONDS, "601"),
			Map.entry(SettingKey.JOB_BATCH_LIMIT, "1001"),
			Map.entry(SettingKey.RETENTION_YEARS, "21"),
			Map.entry(SettingKey.NIGHT_WINDOW_START, "25:00"),
			Map.entry(SettingKey.NIGHT_WINDOW_START, "22:00:00"),
			Map.entry(SettingKey.NIGHT_WINDOW_END, "6:00"),
			Map.entry(SettingKey.MIN_MOBILE_APP_VERSION, "1.0"),
			Map.entry(SettingKey.HOLIDAYS, "[\"2026-13-01\"]"),
			Map.entry(SettingKey.HOLIDAYS, "{}"),
			Map.entry(SettingKey.HOLIDAYS, "[\"2026-08-22\"]"),
			Map.entry(SettingKey.COMPENSATORY_WORKDAYS, "[\"2026-01-01\"]"),
			Map.entry(SettingKey.CONSENT_TEXT, "   "),
			Map.entry(SettingKey.CONSENT_VERSION, "99")
		);

		for (Map.Entry<SettingKey, String> invalid : invalidInputs) {
			String body = jsonMapper.writeValueAsString(Map.of("value", invalid.getValue()));
			mockMvc.perform(webPatch("/api/v1/admin/settings/" + invalid.getKey().key(), body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fields[0].field").value("value"));
		}

		mockMvc.perform(webPatch("/api/v1/admin/settings/" + SettingKey.CONSENT_TEXT.key(), "{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("value"));

		assertThat(settingsService.snapshot()).isEqualTo(baselineSettings);
		assertThat(countConfigChangeEvents()).isEqualTo(eventsBefore);
	}

	@Test
	void supportsSequentialLastWriterWinsUpdates() throws Exception {
		UUID secondAdminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.settings.second." + UUID.randomUUID(),
			"Quản trị viên 2",
			ADMIN_PASSWORD,
			false
		);
		Cookie secondAdminCookie = new Cookie(
			authProperties.cookieName(),
			authProbeSupport.createSession(secondAdminId, Role.ADMIN).rawToken()
		);

		mockMvc.perform(webPatch(
				"/api/v1/admin/settings/" + SettingKey.DUPLICATE_RADIUS_METERS.key(),
				"{\"value\":\"150\"}",
				adminCookie
			))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.value").value("150"));

		mockMvc.perform(webPatch(
				"/api/v1/admin/settings/" + SettingKey.DUPLICATE_RADIUS_METERS.key(),
				"{\"value\":\"220\"}",
				secondAdminCookie
			))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.value").value("220"));

		assertThat(settingsService.getString(SettingKey.DUPLICATE_RADIUS_METERS)).isEqualTo("220");
	}

	@Test
	void incrementsConsentVersionAtomicallyOnlyWhenConsentTextChangesAndRollsBackOnError() throws Exception {
		String originalText = baselineSettings.get(SettingKey.CONSENT_TEXT);
		int originalVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));

		// Saving identical consent text must not bump consent_version, update updatedAt, or record history
		Instant originalUpdatedAt = jdbcTemplate.queryForObject(
			"SELECT updated_at FROM setting WHERE key = ?",
			Instant.class,
			SettingKey.CONSENT_TEXT.key()
		);
		int eventsBefore = countConfigChangeEvents();
		mockMvc.perform(webPatch(
				"/api/v1/admin/settings/" + SettingKey.CONSENT_TEXT.key(),
				jsonMapper.writeValueAsString(Map.of("value", originalText))
			))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.value").value(originalText));
		assertThat(settingsService.getInt(SettingKey.CONSENT_VERSION)).isEqualTo(originalVersion);
		assertThat(countConfigChangeEvents()).isEqualTo(eventsBefore);
		assertThat(jdbcTemplate.queryForObject(
			"SELECT updated_at FROM setting WHERE key = ?",
			Instant.class,
			SettingKey.CONSENT_TEXT.key()
		)).isEqualTo(originalUpdatedAt);

		String updatedText = originalText + " (Phiên bản cập nhật)";
		mockMvc.perform(webPatch(
				"/api/v1/admin/settings/" + SettingKey.CONSENT_TEXT.key(),
				jsonMapper.writeValueAsString(Map.of("value", updatedText))
			))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.key").value(SettingKey.CONSENT_TEXT.key()))
			.andExpect(jsonPath("$.value").value(updatedText));

		assertThat(settingsService.getString(SettingKey.CONSENT_TEXT)).isEqualTo(updatedText);
		assertThat(settingsService.getInt(SettingKey.CONSENT_VERSION)).isEqualTo(originalVersion + 1);

		Map<String, Object> event = latestConfigChangeEvent();
		JsonNode payload = jsonMapper.readTree(event.get("payload_text").toString());
		assertThat(payload.path("key").asString()).isEqualTo(SettingKey.CONSENT_TEXT.key());
		assertThat(payload.path("oldValue").asString()).isEqualTo(originalText);
		assertThat(payload.path("newValue").asString()).isEqualTo(updatedText);
		assertThat(payload.path("consentVersion").asInt()).isEqualTo(originalVersion + 1);

		// Simulate mid-transaction failure when reading/parsing consent_version: consent_text must roll back
		jdbcTemplate.update(
			"UPDATE setting SET value = 'corrupted-int' WHERE key = ?",
			SettingKey.CONSENT_VERSION.key()
		);
		AuthenticatedActor actor = new AuthenticatedActor(adminId, Role.ADMIN, ClientType.WEB, UUID.randomUUID());
		assertThatThrownBy(() -> settingsService.updateAdminSetting(
				actor,
				SettingKey.CONSENT_TEXT.key(),
				new AdminUpdateSettingRequest("Nội dung mới sẽ bị rollback")
			))
			.isInstanceOf(NumberFormatException.class);
		assertThat(settingsService.getString(SettingKey.CONSENT_TEXT)).isEqualTo(updatedText);
	}

	@Test
	void updatesMinMobileVersionNightWindowHolidaysAndCompensatoryWorkdays() throws Exception {
		List<Map.Entry<SettingKey, String>> validUpdates = List.of(
			Map.entry(SettingKey.MAX_UPLOAD_SIZE_MB, "25"),
			Map.entry(SettingKey.MIN_MOBILE_APP_VERSION, "1.2.3"),
			Map.entry(SettingKey.NIGHT_WINDOW_START, "21:30"),
			Map.entry(SettingKey.HOLIDAYS, "[\"2026-01-01\",\"2026-05-01\"]"),
			Map.entry(SettingKey.COMPENSATORY_WORKDAYS, "[\"2026-08-29\"]")
		);

		for (Map.Entry<SettingKey, String> update : validUpdates) {
			String body = jsonMapper.writeValueAsString(Map.of("value", update.getValue()));
			mockMvc.perform(webPatch("/api/v1/admin/settings/" + update.getKey().key(), body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value(update.getKey().key()))
				.andExpect(jsonPath("$.value").value(update.getValue()));
			assertThat(settingsService.getString(update.getKey())).isEqualTo(update.getValue());
		}
	}

	@Test
	void mapProviderMigrationKeepsAdminEditsAndBumpsConsentVersionOnce() throws Exception {
		int originalVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		String migration = new ClassPathResource("db/migration/V202612291530__update_consent_map_provider.sql")
			.getContentAsString(StandardCharsets.UTF_8);
		jdbcTemplate.update(
			"UPDATE setting SET value = ? WHERE key = ?",
			"Admin đã sửa. Ngoại lệ là tọa độ gửi tới Map Service (Google Maps Platform). Hết.",
			SettingKey.CONSENT_TEXT.key()
		);

		jdbcTemplate.execute(migration);
		jdbcTemplate.execute(migration);

		assertThat(settingsService.getString(SettingKey.CONSENT_TEXT))
			.isEqualTo("Admin đã sửa. Ngoại lệ là tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ. Hết.");
		assertThat(settingsService.getInt(SettingKey.CONSENT_VERSION)).isEqualTo(originalVersion + 1);
	}

	@Test
	void typedLocationMigrationKeepsAdminEditsAndBumpsConsentVersionOnce() throws Exception {
		int originalVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		String migration = new ClassPathResource("db/migration/V202612291650__update_consent_typed_location.sql")
			.getContentAsString(StandardCharsets.UTF_8);
		jdbcTemplate.update(
			"UPDATE setting SET value = ? WHERE key = ?",
			"Admin đã sửa. Ngoại lệ là tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ. Hết.",
			SettingKey.CONSENT_TEXT.key()
		);

		jdbcTemplate.execute(migration);
		jdbcTemplate.execute(migration);

		assertThat(settingsService.getString(SettingKey.CONSENT_TEXT)).isEqualTo(
			"Admin đã sửa. Ngoại lệ là tọa độ và vị trí Người gửi tự nhập, gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ. Hết."
		);
		assertThat(settingsService.getInt(SettingKey.CONSENT_VERSION)).isEqualTo(originalVersion + 1);
	}

	@Test
	void concurrentConsentTextUpdatesPreserveSequentialVersionIncrements() throws Exception {
		int originalVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		int eventsBefore = countConfigChangeEvents();
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		AuthenticatedActor actor = new AuthenticatedActor(adminId, Role.ADMIN, ClientType.WEB, UUID.randomUUID());

		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<AdminSettingItemResponse> first = executor.submit(() -> {
				ready.countDown();
				assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
				return settingsService.updateAdminSetting(
					actor,
					SettingKey.CONSENT_TEXT.key(),
					new AdminUpdateSettingRequest("Nội dung đồng ý đồng thời A")
				);
			});
			Future<AdminSettingItemResponse> second = executor.submit(() -> {
				ready.countDown();
				assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
				return settingsService.updateAdminSetting(
					actor,
					SettingKey.CONSENT_TEXT.key(),
					new AdminUpdateSettingRequest("Nội dung đồng ý đồng thời B")
				);
			});

			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();
			first.get(15, TimeUnit.SECONDS);
			second.get(15, TimeUnit.SECONDS);
		}

		assertThat(settingsService.getInt(SettingKey.CONSENT_VERSION)).isEqualTo(originalVersion + 2);
		assertThat(countConfigChangeEvents()).isEqualTo(eventsBefore + 2);
		List<Integer> recordedVersions = jdbcTemplate.queryForList(
			"""
			SELECT (payload ->> 'consentVersion')::int
			FROM history_event
			WHERE scope = 'CONFIG'
			  AND event_type = 'SETTING_CONFIG_CHANGED'
			  AND payload ->> 'key' = 'consent_text'
			ORDER BY occurred_at DESC
			LIMIT 2
			""",
			Integer.class
		);
		assertThat(recordedVersions).containsExactlyInAnyOrder(originalVersion + 1, originalVersion + 2);
	}

	private JsonNode findItem(JsonNode items, String key) {
		for (JsonNode item : items) {
			if (key.equals(item.path("key").asString())) {
				return item;
			}
		}
		throw new AssertionError("Setting key not found in response: " + key);
	}

	private int countConfigChangeEvents() {
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'SETTING_CONFIG_CHANGED'",
			Integer.class
		);
		return count != null ? count : 0;
	}

	private Map<String, Object> latestConfigChangeEvent() {
		return jdbcTemplate.queryForMap(
			"""
			SELECT scope, actor_type, actor_user_id, event_type, payload::text AS payload_text
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'SETTING_CONFIG_CHANGED'
			ORDER BY occurred_at DESC
			LIMIT 1
			"""
		);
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
