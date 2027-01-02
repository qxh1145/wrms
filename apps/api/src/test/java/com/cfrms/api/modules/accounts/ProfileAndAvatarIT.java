package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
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
class ProfileAndAvatarIT {

	private static final String TEST_CREDENTIAL = "test-only-profile-fixture";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private SettingsService settingsService;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	private byte[] samplePng() throws Exception {
		return samplePng(32, 32);
	}

	private byte[] samplePng(int width, int height) throws Exception {
		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.BLUE);
		g.fillRect(0, 0, width, height);
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "png", out);
		return out.toByteArray();
	}

	@Test
	void getMeAndPatchMeSupportAllStaffProfileFieldsAndAvoidRawPiiInHistory() throws Exception {
		UUID kthtdtId = jdbcTemplate.queryForObject("SELECT id FROM unit WHERE code = 'KTHTDT'", UUID.class);
		UUID assigneeId = authProbeSupport.insertStaffUser(
			Role.TASK_ASSIGNEE, "profile.assignee", "Trần Văn Cũ", TEST_CREDENTIAL, false
		);
		jdbcTemplate.update(
			"UPDATE \"user\" SET unit_id = ?, position = ? WHERE id = ?",
			kthtdtId, "Chuyên viên hiện trường", assigneeId
		);
		CreatedSession session = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);
		String appVersion = settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);

		mockMvc.perform(get("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header("X-App-Version", appVersion))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(assigneeId.toString()))
			.andExpect(jsonPath("$.unitId").value(kthtdtId.toString()))
			.andExpect(jsonPath("$.unitCode").value("KTHTDT"))
			.andExpect(jsonPath("$.position").value("Chuyên viên hiện trường"))
			.andExpect(jsonPath("$.yearOfBirth").value(Matchers.nullValue()))
			.andExpect(jsonPath("$.phone").value(Matchers.nullValue()))
			.andExpect(jsonPath("$.email").value(Matchers.nullValue()))
			.andExpect(jsonPath("$.avatarUrl").value(Matchers.nullValue()));

		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header("X-App-Version", appVersion)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"fullName":"Trần Văn Mới","yearOfBirth":1992,"phone":"0901234567","email":"tran@hoaxuan.gov.vn"}
					"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Văn Mới"))
			.andExpect(jsonPath("$.yearOfBirth").value(1992))
			.andExpect(jsonPath("$.phone").value("0901234567"))
			.andExpect(jsonPath("$.email").value("tran@hoaxuan.gov.vn"))
			.andExpect(jsonPath("$.unitId").value(kthtdtId.toString()))
			.andExpect(jsonPath("$.position").value("Chuyên viên hiện trường"));

		String historyPayload = jdbcTemplate.queryForObject(
			"""
			SELECT payload::text
			FROM history_event
			WHERE event_type = 'ACCOUNT_PROFILE_UPDATED'
			  AND payload->>'targetUserId' = ?
			""",
			String.class,
			assigneeId.toString()
		);
		assertThat(historyPayload)
			.doesNotContain("0901234567")
			.doesNotContain("tran@hoaxuan.gov.vn")
			.doesNotContain("1992")
			.doesNotContain("Trần Văn Mới");
		JsonNode payloadNode = jsonMapper.readTree(historyPayload);
		assertThat(payloadNode.path("changedFields").toString())
			.contains("fullName", "yearOfBirth", "phone", "email");

		// Omitted optional fields preserve existing DB values.
		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header("X-App-Version", appVersion)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Trần Văn Giữ Nguyên\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Văn Giữ Nguyên"))
			.andExpect(jsonPath("$.yearOfBirth").value(1992))
			.andExpect(jsonPath("$.phone").value("0901234567"))
			.andExpect(jsonPath("$.email").value("tran@hoaxuan.gov.vn"));

		// Omitted fullName preserves existing fullName; explicit null fullName is rejected.
		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header("X-App-Version", appVersion)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"phone\":\"0909888777\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Trần Văn Giữ Nguyên"))
			.andExpect(jsonPath("$.yearOfBirth").value(1992))
			.andExpect(jsonPath("$.phone").value("0909888777"))
			.andExpect(jsonPath("$.email").value("tran@hoaxuan.gov.vn"));

		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header("X-App-Version", appVersion)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":null}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("fullName"));

		// Disallowed properties fail with 400 MALFORMED_REQUEST.
		for (String forbidden : List.of(
			"{\"fullName\":\"X\",\"id\":\"" + UUID.randomUUID() + "\"}",
			"{\"fullName\":\"X\",\"role\":\"ADMIN\"}",
			"{\"fullName\":\"X\",\"username\":\"hack\"}",
			"{\"fullName\":\"X\",\"unitId\":\"" + kthtdtId + "\"}",
			"{\"fullName\":\"X\",\"position\":\"Boss\"}",
			"{\"fullName\":\"X\",\"avatarImageId\":\"" + UUID.randomUUID() + "\"}"
		)) {
			mockMvc.perform(patch("/api/v1/me")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
					.header("X-App-Version", appVersion)
					.contentType(MediaType.APPLICATION_JSON)
					.content(forbidden))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
		}
	}

	@Test
	void wardLeaderCanUpdateOwnProfileAndAvatarWhileUploadsRemainForbidden() throws Exception {
		UUID leaderId = authProbeSupport.insertStaffUser(
			Role.WARD_LEADER, "leader.profile", "Lãnh đạo A", TEST_CREDENTIAL, false
		);
		CreatedSession session = authProbeSupport.createSession(leaderId, Role.WARD_LEADER);
		Cookie cookie = new Cookie(authProperties.cookieName(), session.rawToken());

		// Missing X-Client CSRF check fails with 403.
		mockMvc.perform(patch("/api/v1/me")
				.cookie(cookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Lãnh đạo B\"}"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		MockMultipartFile avatarFile = new MockMultipartFile("file", "avatar.png", "image/png", samplePng());
		mockMvc.perform(multipart("/api/v1/me/avatar").file(avatarFile).cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		mockMvc.perform(delete("/api/v1/me/avatar").cookie(cookie))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		// /api/v1/uploads/** stays 403 for WARD_LEADER.
		mockMvc.perform(multipart("/api/v1/uploads")
				.file(avatarFile)
				.param("source", "LIBRARY")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden());

		// /api/v1/me/avatar upload + signed URL download + delete succeeds for WARD_LEADER.
		MvcResult uploaded = mockMvc.perform(multipart("/api/v1/me/avatar")
				.file(avatarFile)
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.avatarUrl").isString())
			.andReturn();
		String avatarUrl = jsonMapper.readTree(uploaded.getResponse().getContentAsString(StandardCharsets.UTF_8))
			.path("avatarUrl").asString();
		mockMvc.perform(get(avatarUrl)).andExpect(status().isOk());
		UUID firstImageId = jdbcTemplate.queryForObject(
			"SELECT avatar_image_id FROM \"user\" WHERE id = ?", UUID.class, leaderId
		);
		// Small 32x32 avatar is not upscaled.
		assertThat(jdbcTemplate.queryForMap("SELECT width, height FROM image WHERE id = ?", firstImageId))
			.containsEntry("width", 32)
			.containsEntry("height", 32);

		// Replacing with a large 800x400 avatar downscales to fit within 512px while keeping aspect ratio.
		MockMultipartFile largeAvatarFile = new MockMultipartFile(
			"file", "large-avatar.png", "image/png", samplePng(800, 400)
		);
		MvcResult replaced = mockMvc.perform(multipart("/api/v1/me/avatar")
				.file(largeAvatarFile)
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.avatarUrl").isString())
			.andReturn();
		assertThat(replaced.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains("avatarUrl");
		UUID secondImageId = jdbcTemplate.queryForObject(
			"SELECT avatar_image_id FROM \"user\" WHERE id = ?", UUID.class, leaderId
		);
		assertThat(secondImageId).isNotEqualTo(firstImageId);
		assertThat(jdbcTemplate.queryForMap("SELECT width, height FROM image WHERE id = ?", secondImageId))
			.containsEntry("width", 512)
			.containsEntry("height", 256);

		mockMvc.perform(delete("/api/v1/me/avatar")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.avatarUrl").value(Matchers.nullValue()));

		Integer avatarEvents = jdbcTemplate.queryForObject(
			"""
			SELECT COUNT(*)
			FROM history_event
			WHERE event_type = 'ACCOUNT_PROFILE_UPDATED'
			  AND payload->>'targetUserId' = ?
			  AND payload->'changedFields' @> '["avatar"]'::jsonb
			""",
			Integer.class,
			leaderId.toString()
		);
		assertThat(avatarEvents).isEqualTo(3);
	}

	@Test
	void residentCannotEditStaffFieldsOrAvatarAndMustChangePasswordBlocksProfileAndAvatar() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-res-1");
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Cư dân\",\"phone\":\"0901234567\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("phone"));

		// Explicit null or empty string for disallowed RESIDENT fields is also rejected.
		mockMvc.perform(patch("/api/v1/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Cư dân\",\"yearOfBirth\":null,\"phone\":\"\",\"email\":null}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[*].field", Matchers.containsInAnyOrder(
				"yearOfBirth", "phone", "email"
			)));

		mockMvc.perform(multipart("/api/v1/me/avatar")
				.file(new MockMultipartFile("file", "a.png", "image/png", samplePng()))
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken()))
			.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/v1/me/avatar")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken()))
			.andExpect(status().isForbidden());

		// mustChangePassword blocks PATCH /me and POST/DELETE /me/avatar.
		UUID pendingOfficerId = authProbeSupport.insertStaffUser(
			Role.WARD_OFFICER, "pending.profile", "Chờ Đổi MK", TEST_CREDENTIAL, true
		);
		CreatedSession pendingSession = authProbeSupport.createSession(pendingOfficerId, Role.WARD_OFFICER);
		Cookie pendingCookie = new Cookie(authProperties.cookieName(), pendingSession.rawToken());

		mockMvc.perform(patch("/api/v1/me")
				.cookie(pendingCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Chặn\"}"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(multipart("/api/v1/me/avatar")
				.file(new MockMultipartFile("file", "a.png", "image/png", samplePng()))
				.cookie(pendingCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

		mockMvc.perform(delete("/api/v1/me/avatar")
				.cookie(pendingCookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
	}
}
