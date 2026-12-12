package com.cfrms.api.core.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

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
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.idempotency.IdempotencyHeaders;
import com.cfrms.api.core.settings.MobileAppVersionFilter;
import com.cfrms.api.core.settings.SettingKey;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class UploadEndpointIT {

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
	private StorageProperties storageProperties;

	@BeforeEach
	void cleanTables() {
		jdbcTemplate.update("DELETE FROM image");
		jdbcTemplate.update("DELETE FROM idempotency_key WHERE command_name = 'UPLOAD_IMAGE'");
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void uploadsValidImagePersistsImageRowAndStoresFileOnDisk() throws Exception {
		UUID userId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		CreatedSession session = authProbeSupport.createSession(userId, Role.TASK_ASSIGNEE);

		MockMultipartFile file = new MockMultipartFile(
			"file",
			"photo.jpg",
			MediaType.IMAGE_JPEG_VALUE,
			createSampleJpeg(24, 16)
		);

		MvcResult result = mockMvc.perform(authenticatedUpload(Role.TASK_ASSIGNEE, session, file)
				.param("source", "CAMERA")
				.param("capturedAt", "2026-12-06T10:15:30Z")
				.param("lat", "16.0123")
				.param("lng", "108.2345"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.uploadId").isNotEmpty())
			.andReturn();

		JsonNode body = jsonMapper.readTree(result.getResponse().getContentAsString());
		UUID uploadId = UUID.fromString(body.path("uploadId").asText());

		Map<String, Object> row = jdbcTemplate.queryForMap(
			"""
			SELECT storage_key, uploader_id, source, content_type, size_bytes, width, height,
			       captured_at, lat, lng, received_at, hidden_at, purge_after, cleaned_at
			FROM image
			WHERE id = ?
			""",
			uploadId
		);

		assertThat(row.get("uploader_id")).isEqualTo(userId);
		assertThat(row.get("source")).isEqualTo("CAMERA");
		assertThat(row.get("content_type")).isEqualTo("image/jpeg");
		assertThat(((Number) row.get("size_bytes")).longValue()).isPositive();
		assertThat(((Number) row.get("width")).intValue()).isEqualTo(24);
		assertThat(((Number) row.get("height")).intValue()).isEqualTo(16);
		assertThat(row.get("captured_at")).isNotNull();
		assertThat(((Number) row.get("lat")).doubleValue()).isEqualTo(16.0123);
		assertThat(((Number) row.get("lng")).doubleValue()).isEqualTo(108.2345);
		assertThat(row.get("received_at")).isNotNull();
		assertThat(row.get("hidden_at")).isNull();
		assertThat(row.get("purge_after")).isNull();
		assertThat(row.get("cleaned_at")).isNull();

		Path storedFile = storageProperties.rootDir().toAbsolutePath().normalize()
			.resolve(row.get("storage_key").toString());
		assertThat(Files.isRegularFile(storedFile)).isTrue();
	}

	@Test
	void retryWithSameIdempotencyKeyAfterLostResponseReturnsSameUploadIdWithoutNewFile() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT);
		CreatedSession session = authProbeSupport.createSession(residentId, Role.RESIDENT);
		MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, createSampleJpeg(20, 12));
		String key = UUID.randomUUID().toString();

		// First attempt succeeds on the server; the client never sees this response.
		UUID first = uploadIdOf(mockMvc.perform(authenticatedUpload(Role.RESIDENT, session, file)
				.param("source", "LIBRARY")
				.header(IdempotencyHeaders.HEADER_NAME, key))
			.andExpect(status().isOk())
			.andReturn());
		long filesAfterFirst = countStoredFiles();

		// Daily limit is now exhausted, so only a true replay can still return 200.
		jdbcTemplate.update("UPDATE setting SET value = '1' WHERE key = ?", SettingKey.UPLOAD_DAILY_LIMIT.key());
		try {
			UUID retried = uploadIdOf(mockMvc.perform(authenticatedUpload(Role.RESIDENT, session, file)
					.param("source", "LIBRARY")
					.header(IdempotencyHeaders.HEADER_NAME, key))
				.andExpect(status().isOk())
				.andReturn());

			assertThat(retried).isEqualTo(first);
		}
		finally {
			jdbcTemplate.update("UPDATE setting SET value = '50' WHERE key = ?", SettingKey.UPLOAD_DAILY_LIMIT.key());
		}
		assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM image WHERE uploader_id = ?", Long.class, residentId))
			.isEqualTo(1L);
		assertThat(countStoredFiles()).isEqualTo(filesAfterFirst);
	}

	@Test
	void sameIdempotencyKeyWithDifferentImageIsRejectedAndOtherKeysCreateNewUploads() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT);
		CreatedSession session = authProbeSupport.createSession(residentId, Role.RESIDENT);
		MockMultipartFile fileA = new MockMultipartFile("file", "a.jpg", MediaType.IMAGE_JPEG_VALUE, createSampleJpeg(20, 12));
		MockMultipartFile fileB = new MockMultipartFile("file", "b.jpg", MediaType.IMAGE_JPEG_VALUE, createSampleJpeg(12, 20));
		String key = UUID.randomUUID().toString();

		UUID first = uploadIdOf(mockMvc.perform(authenticatedUpload(Role.RESIDENT, session, fileA)
				.param("source", "LIBRARY")
				.header(IdempotencyHeaders.HEADER_NAME, key))
			.andExpect(status().isOk())
			.andReturn());

		mockMvc.perform(authenticatedUpload(Role.RESIDENT, session, fileB)
				.param("source", "LIBRARY")
				.header(IdempotencyHeaders.HEADER_NAME, key))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));

		UUID other = uploadIdOf(mockMvc.perform(authenticatedUpload(Role.RESIDENT, session, fileA)
				.param("source", "LIBRARY")
				.header(IdempotencyHeaders.HEADER_NAME, UUID.randomUUID().toString()))
			.andExpect(status().isOk())
			.andReturn());

		assertThat(other).isNotEqualTo(first);
		assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM image WHERE uploader_id = ?", Long.class, residentId))
			.isEqualTo(2L);
	}

	@Test
	void rejectsUnauthenticatedAndWardLeaderAndInvalidSourceOrNonImageAndOversize() throws Exception {
		MockMultipartFile validFile = new MockMultipartFile(
			"file",
			"photo.jpg",
			MediaType.IMAGE_JPEG_VALUE,
			createSampleJpeg(16, 16)
		);

		mockMvc.perform(multipart("/api/v1/uploads").file(validFile).param("source", "CAMERA"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		UUID leaderId = authProbeSupport.insertUser(Role.WARD_LEADER);
		CreatedSession leaderSession = authProbeSupport.createSession(leaderId, Role.WARD_LEADER);
		mockMvc.perform(authenticatedUpload(Role.WARD_LEADER, leaderSession, validFile).param("source", "WEB_CAPTURE"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT);
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, validFile))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("source"));

		mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, validFile).param("source", "INVALID_SRC"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("source"));

		mockMvc.perform(multipart("/api/v1/uploads")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.MINI_APP.wireValue())
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken())
				.param("source", "LIBRARY"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("file"));

		mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, validFile)
				.param("source", "LIBRARY")
				.param("capturedAt", "not-a-timestamp")
				.param("lat", "16.0"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("capturedAt"))
			.andExpect(jsonPath("$.fields[1].field").value("lng"));

		mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, validFile)
				.param("source", "LIBRARY")
				.param("lat", "95.0")
				.param("lng", "108.0"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("lat"));

		MockMultipartFile fakeImage = new MockMultipartFile(
			"file",
			"fake.jpg",
			MediaType.IMAGE_JPEG_VALUE,
			"plain-text-not-an-image".getBytes(StandardCharsets.UTF_8)
		);
		mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, fakeImage).param("source", "LIBRARY"))
			.andExpect(status().isUnsupportedMediaType())
			.andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));

		// Lower max_upload_size_mb to 1 MB temporarily and send a 1.1 MB payload -> 413 PAYLOAD_TOO_LARGE
		jdbcTemplate.update("UPDATE setting SET value = '1' WHERE key = ?", SettingKey.MAX_UPLOAD_SIZE_MB.key());
		try {
			byte[] oversized = new byte[1_100_000];
			MockMultipartFile bigFile = new MockMultipartFile("file", "big.jpg", MediaType.IMAGE_JPEG_VALUE, oversized);
			mockMvc.perform(authenticatedUpload(Role.RESIDENT, residentSession, bigFile).param("source", "LIBRARY"))
				.andExpect(status().isContentTooLarge())
				.andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));
		}
		finally {
			jdbcTemplate.update("UPDATE setting SET value = '10' WHERE key = ?", SettingKey.MAX_UPLOAD_SIZE_MB.key());
		}
	}

	@Test
	void rejectsWhenDailyUploadLimitIsExceeded() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		MockMultipartFile validFile = new MockMultipartFile(
			"file",
			"photo.jpg",
			MediaType.IMAGE_JPEG_VALUE,
			createSampleJpeg(16, 16)
		);

		jdbcTemplate.update("UPDATE setting SET value = '2' WHERE key = ?", SettingKey.UPLOAD_DAILY_LIMIT.key());
		try {
			mockMvc.perform(authenticatedUpload(Role.WARD_OFFICER, session, validFile).param("source", "WEB_CAPTURE"))
				.andExpect(status().isOk());
			mockMvc.perform(authenticatedUpload(Role.WARD_OFFICER, session, validFile).param("source", "WEB_CAPTURE"))
				.andExpect(status().isOk());
			mockMvc.perform(authenticatedUpload(Role.WARD_OFFICER, session, validFile).param("source", "WEB_CAPTURE"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
		}
		finally {
			jdbcTemplate.update("UPDATE setting SET value = '50' WHERE key = ?", SettingKey.UPLOAD_DAILY_LIMIT.key());
		}
	}

	@Test
	void rejectsWhenDailyUploadByteQuotaIsExceeded() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		MockMultipartFile validFile = new MockMultipartFile(
			"file",
			"photo.jpg",
			MediaType.IMAGE_JPEG_VALUE,
			createSampleJpeg(16, 16)
		);

		// Seed a prior upload today consuming 1 MB so a 1 MB daily quota blocks the next upload
		jdbcTemplate.update(
			"""
			INSERT INTO image (id, storage_key, uploader_id, source, content_type, size_bytes, width, height, received_at)
			VALUES (?, ?, ?, 'WEB_CAPTURE', 'image/jpeg', ?, 16, 16, now())
			""",
			UUID.randomUUID(),
			"aa/" + UUID.randomUUID() + ".jpg",
			officerId,
			1024L * 1024L
		);
		jdbcTemplate.update("UPDATE setting SET value = '1' WHERE key = ?", SettingKey.UPLOAD_DAILY_QUOTA_MB.key());
		try {
			mockMvc.perform(authenticatedUpload(Role.WARD_OFFICER, session, validFile).param("source", "WEB_CAPTURE"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
		}
		finally {
			jdbcTemplate.update("UPDATE setting SET value = '200' WHERE key = ?", SettingKey.UPLOAD_DAILY_QUOTA_MB.key());
		}
	}

	private MockMultipartHttpServletRequestBuilder authenticatedUpload(
			Role role,
			CreatedSession session,
			MockMultipartFile file) {
		ClientType client = role.expectedClientType();
		MockMultipartHttpServletRequestBuilder builder = multipart("/api/v1/uploads")
			.file(file)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, client.wireValue());
		if (client == ClientType.WEB) {
			return builder.cookie(new Cookie(authProperties.cookieName(), session.rawToken()));
		}
		if (client == ClientType.MOBILE) {
			builder.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0");
		}
		return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken());
	}

	private UUID uploadIdOf(MvcResult result) throws Exception {
		JsonNode body = jsonMapper.readTree(result.getResponse().getContentAsString());
		return UUID.fromString(body.path("uploadId").asText());
	}

	private long countStoredFiles() throws Exception {
		Path root = storageProperties.rootDir().toAbsolutePath().normalize();
		if (!Files.isDirectory(root)) {
			return 0;
		}
		try (Stream<Path> paths = Files.walk(root)) {
			return paths.filter(Files::isRegularFile).count();
		}
	}

	private static byte[] createSampleJpeg(int width, int height) throws Exception {
		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.GREEN);
		g.fillRect(0, 0, width, height);
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "jpg", out);
		return out.toByteArray();
	}
}
