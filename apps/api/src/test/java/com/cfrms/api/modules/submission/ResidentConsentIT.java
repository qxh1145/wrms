package com.cfrms.api.modules.submission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.OffsetDateTime;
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
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class ResidentConsentIT {

	private static final String CONSENT_PATH = "/api/v1/resident/consent";
	private static final String ADMIN_PASSWORD = "test-only-admin-consent-fixture";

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

	private Map<SettingKey, String> baselineSettings;
	private UUID residentId;
	private String residentToken;
	private UUID otherResidentId;
	private String otherResidentToken;

	@BeforeEach
	void setUp() {
		authProbeSupport.cleanAuthTables();
		baselineSettings = settingsService.snapshot();
		residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-consent-1-" + UUID.randomUUID());
		residentToken = authProbeSupport.createSession(residentId, Role.RESIDENT, ClientType.MINI_APP).rawToken();
		otherResidentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-consent-2-" + UUID.randomUUID());
		otherResidentToken = authProbeSupport.createSession(otherResidentId, Role.RESIDENT, ClientType.MINI_APP).rawToken();
	}

	@AfterEach
	void tearDown() {
		jdbcTemplate.update("DELETE FROM consent");
		if (baselineSettings != null) {
			for (Map.Entry<SettingKey, String> entry : baselineSettings.entrySet()) {
				jdbcTemplate.update(
					"UPDATE setting SET value = ? WHERE key = ?",
					entry.getValue(),
					entry.getKey().key()
				);
			}
		}
	}

	@Test
	void enforcesAuthAndResidentOnlyRoleAndIsolatesPerCaller() throws Exception {
		// Unauthenticated -> 401 on GET and POST
		mockMvc.perform(get(CONSENT_PATH))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		mockMvc.perform(post(CONSENT_PATH)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":1}"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		// Non-RESIDENT roles -> 403 on GET and POST
		for (Role role : List.of(Role.ADMIN, Role.WARD_OFFICER, Role.WARD_LEADER, Role.TASK_ASSIGNEE)) {
			UUID staffId = authProbeSupport.insertUser(role);
			CreatedSession session = authProbeSupport.createSession(staffId, role);
			if (role == Role.TASK_ASSIGNEE) {
				mockMvc.perform(get(CONSENT_PATH)
						.header("Authorization", "Bearer " + session.rawToken())
						.header("X-Client", "mobile")
						.header("X-App-Version", "0.1.0"))
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.code").value("FORBIDDEN"));
				mockMvc.perform(post(CONSENT_PATH)
						.header("Authorization", "Bearer " + session.rawToken())
						.header("X-Client", "mobile")
						.header("X-App-Version", "0.1.0")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"version\":1}"))
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.code").value("FORBIDDEN"));
			}
			else {
				Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());
				mockMvc.perform(get(CONSENT_PATH).cookie(cookie))
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.code").value("FORBIDDEN"));
				mockMvc.perform(post(CONSENT_PATH)
						.cookie(cookie)
						.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"version\":1}"))
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.code").value("FORBIDDEN"));
			}
		}

		// Resident 1 sees unconsented default content
		int activeVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		mockMvc.perform(get(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value(activeVersion))
			.andExpect(jsonPath("$.content").value(baselineSettings.get(SettingKey.CONSENT_TEXT)))
			.andExpect(jsonPath("$.consented").value(false))
			.andExpect(jsonPath("$.consentedAt").isEmpty());

		// Resident 1 accepts -> Resident 2 remains unconsented
		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":" + activeVersion + "}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.consented").value(true));

		mockMvc.perform(get(CONSENT_PATH)
				.header("Authorization", "Bearer " + otherResidentToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.consented").value(false))
			.andExpect(jsonPath("$.consentedAt").isEmpty());
	}

	@Test
	void defaultConsentContentAndHiddenRetentionSettingCoverRequiredClauses() {
		assertThat(settingsService.getInt(SettingKey.HIDDEN_DATA_RETENTION_DAYS)).isEqualTo(90);
		String content = settingsService.getString(SettingKey.CONSENT_TEXT);
		String retentionYears = settingsService.getString(SettingKey.RETENTION_YEARS);
		assertThat(content)
			.contains("ảnh hiện trường", "vị trí", "thông tin liên hệ")
			.contains("Admin", "Cán bộ phường", "Lãnh đạo UBND phường", "Cán bộ phòng ban được giao việc")
			.contains("90 ngày")
			.contains(retentionYears + " năm")
			.contains("Google Maps Platform")
			.contains("cấp trên", "Công an phường", "đơn vị thu gom chất thải nguy hại")
			.contains("không kèm họ tên và số điện thoại");
	}

	@Test
	void acceptsConsentStoresBackendTimestampAndHandlesVersionBumpWithoutDeletingOldRow() throws Exception {
		int v1 = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		Instant beforeAccept = Instant.now();

		MvcResult acceptV1Result = mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":" + v1 + "}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value(v1))
			.andExpect(jsonPath("$.consented").value(true))
			.andReturn();
		Instant afterAccept = Instant.now();

		JsonNode acceptV1Body = jsonMapper.readTree(acceptV1Result.getResponse().getContentAsString());
		Instant v1Timestamp = Instant.parse(acceptV1Body.path("consentedAt").asString());
		assertThat(v1Timestamp).isBetween(beforeAccept.minusSeconds(2), afterAccept.plusSeconds(2));

		// Subsequent GET reflects consented=true and same timestamp
		mockMvc.perform(get(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value(v1))
			.andExpect(jsonPath("$.consented").value(true))
			.andExpect(jsonPath("$.consentedAt").value(acceptV1Body.path("consentedAt").asString()));

		// Admin updates consent_text -> consent_version increments to v1 + 1
		UUID adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.consent." + UUID.randomUUID(),
			"Quản trị viên",
			ADMIN_PASSWORD,
			false
		);
		Cookie adminCookie = new Cookie(
			authProperties.cookieName(),
			authProbeSupport.createSession(adminId, Role.ADMIN).rawToken()
		);
		String updatedContent = baselineSettings.get(SettingKey.CONSENT_TEXT) + " (Cập nhật thử nghiệm)";
		String patchBody = jsonMapper.writeValueAsString(Map.of("value", updatedContent));
		mockMvc.perform(patch("/api/v1/admin/settings/" + SettingKey.CONSENT_TEXT.key())
				.cookie(adminCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content(patchBody))
			.andExpect(status().isOk());

		int v2 = v1 + 1;

		// Resident must consent again for v2
		mockMvc.perform(get(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value(v2))
			.andExpect(jsonPath("$.content").value(updatedContent))
			.andExpect(jsonPath("$.consented").value(false))
			.andExpect(jsonPath("$.consentedAt").isEmpty());

		// Submitting outdated v1 returns 409 CONSENT_VERSION_OUTDATED and writes nothing
		int countBeforeOutdated = countConsentRows(residentId);
		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":" + v1 + "}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CONSENT_VERSION_OUTDATED"));
		assertThat(countConsentRows(residentId)).isEqualTo(countBeforeOutdated);

		// Accept v2 -> both v1 and v2 rows exist, v1 row preserves original timestamp
		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":" + v2 + "}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value(v2))
			.andExpect(jsonPath("$.consented").value(true));

		assertThat(countConsentRows(residentId)).isEqualTo(2);
		OffsetDateTime storedV1At = jdbcTemplate.queryForObject(
			"SELECT consented_at FROM consent WHERE user_id = ? AND version = ?",
			OffsetDateTime.class,
			residentId,
			v1
		);
		assertThat(storedV1At).isNotNull();
		assertThat(storedV1At.toInstant()).isEqualTo(v1Timestamp);
	}

	@Test
	void rejectsInvalidPayloadAndOutdatedFutureVersion() throws Exception {
		int activeVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));

		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

		mockMvc.perform(post(CONSENT_PATH)
				.header("Authorization", "Bearer " + residentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"version\":" + (activeVersion + 5) + "}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("CONSENT_VERSION_OUTDATED"));

		assertThat(countConsentRows(residentId)).isZero();
	}

	@Test
	void repeatedAndConcurrentAcceptKeepSingleRowAndOriginalTimestamp() throws Exception {
		int activeVersion = Integer.parseInt(baselineSettings.get(SettingKey.CONSENT_VERSION));
		String payload = "{\"version\":" + activeVersion + "}";

		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
			Future<MvcResult> f1 = pool.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return mockMvc.perform(post(CONSENT_PATH)
						.header("Authorization", "Bearer " + residentToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
					.andReturn();
			});
			Future<MvcResult> f2 = pool.submit(() -> {
				ready.countDown();
				start.await(5, TimeUnit.SECONDS);
				return mockMvc.perform(post(CONSENT_PATH)
						.header("Authorization", "Bearer " + residentToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
					.andReturn();
			});
			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();

			MvcResult r1 = f1.get(15, TimeUnit.SECONDS);
			MvcResult r2 = f2.get(15, TimeUnit.SECONDS);
			assertThat(r1.getResponse().getStatus()).isEqualTo(200);
			assertThat(r2.getResponse().getStatus()).isEqualTo(200);
			String ts1 = jsonMapper.readTree(r1.getResponse().getContentAsString()).path("consentedAt").asString();
			String ts2 = jsonMapper.readTree(r2.getResponse().getContentAsString()).path("consentedAt").asString();
			assertThat(ts1).isEqualTo(ts2);

			// Replay again sequentially -> still single row with same consented_at
			mockMvc.perform(post(CONSENT_PATH)
					.header("Authorization", "Bearer " + residentToken)
					.contentType(MediaType.APPLICATION_JSON)
					.content(payload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.consentedAt").value(ts1));
		}

		assertThat(countConsentRows(residentId)).isEqualTo(1);
	}

	private int countConsentRows(UUID userId) {
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM consent WHERE user_id = ?",
			Integer.class,
			userId
		);
		return count != null ? count : 0;
	}
}
