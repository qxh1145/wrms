package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.storage.ImageSource;
import com.cfrms.api.core.storage.StorageProperties;
import com.cfrms.api.core.storage.StorageService;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class UnattachedImageCleanupJobIT {

	@Autowired
	private UnattachedImageCleanupUseCase unattachedImageCleanupUseCase;

	@Autowired
	private StorageService storageService;

	@Autowired
	private StorageProperties storageProperties;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcClient jdbcClient;

	@BeforeEach
	@AfterEach
	void cleanAndRestoreSettings() {
		jdbcClient.sql("DELETE FROM job_run").update();
		jdbcClient.sql("UPDATE \"user\" SET avatar_image_id = NULL WHERE avatar_image_id IS NOT NULL").update();
		jdbcClient.sql("DELETE FROM image").update();
		jdbcClient.sql("UPDATE setting SET value = '50' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void cleansExpiredUnattachedUploadsDeletesFilesSetsCleanedAtAndTriggersUploadExpired() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-cleanup-1");
		AuthenticatedActor actor = new AuthenticatedActor(residentId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());

		UUID expiredUploadId = uploadSamplePng(actor, "expired.png");
		UUID freshUploadId = uploadSamplePng(actor, "fresh.png");

		String expiredStorageKey = jdbcClient.sql("SELECT storage_key FROM image WHERE id = :id")
			.param("id", expiredUploadId)
			.query(String.class)
			.single();
		String freshStorageKey = jdbcClient.sql("SELECT storage_key FROM image WHERE id = :id")
			.param("id", freshUploadId)
			.query(String.class)
			.single();

		Path blobRoot = storageProperties.rootDir().toAbsolutePath().normalize();
		Path expiredBlobPath = blobRoot.resolve(expiredStorageKey);
		Path freshBlobPath = blobRoot.resolve(freshStorageKey);
		assertThat(Files.isRegularFile(expiredBlobPath)).isTrue();
		assertThat(Files.isRegularFile(freshBlobPath)).isTrue();

		// Push expiredUploadId beyond unattached_upload_ttl_hours (72h default).
		Instant expiredTime = Instant.now().minus(73, ChronoUnit.HOURS);
		jdbcClient.sql("UPDATE image SET received_at = :ts WHERE id = :id")
			.param("ts", OffsetDateTime.ofInstant(expiredTime, ZoneOffset.UTC))
			.param("id", expiredUploadId)
			.update();

		int cleaned = unattachedImageCleanupUseCase.cleanExpiredUploads();
		assertThat(cleaned).isEqualTo(1);

		assertThat(Files.exists(expiredBlobPath)).isFalse();
		assertThat(Files.isRegularFile(freshBlobPath)).isTrue();

		Object expiredCleanedAt = jdbcClient.sql("SELECT cleaned_at FROM image WHERE id = :id")
			.param("id", expiredUploadId)
			.query()
			.singleRow()
			.get("cleaned_at");
		Object freshCleanedAt = jdbcClient.sql("SELECT cleaned_at FROM image WHERE id = :id")
			.param("id", freshUploadId)
			.query()
			.singleRow()
			.get("cleaned_at");
		assertThat(expiredCleanedAt).isNotNull();
		assertThat(freshCleanedAt).isNull();

		// Story 0.10 command check rejects cleaned uploadId with UPLOAD_EXPIRED.
		assertThatThrownBy(() -> storageService.requireOwnedActiveUpload(expiredUploadId, residentId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UPLOAD_EXPIRED);
		storageService.requireOwnedActiveUpload(freshUploadId, residentId);

		Map<String, Object> jobRun = jdbcClient.sql(
			"SELECT job_name, status, processed_count FROM job_run"
		).query().singleRow();
		assertThat(jobRun.get("job_name")).isEqualTo("UNATTACHED_IMAGE_CLEANUP");
		assertThat(jobRun.get("status")).isEqualTo("SUCCEEDED");
		assertThat(jobRun.get("processed_count")).isEqualTo(1);
	}

	@Test
	void respectsJobBatchLimitWhenMultipleExpiredUploadsExist() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-cleanup-batch");
		AuthenticatedActor actor = new AuthenticatedActor(residentId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());

		UUID upload1 = uploadSamplePng(actor, "old-1.png");
		UUID upload2 = uploadSamplePng(actor, "old-2.png");
		UUID upload3 = uploadSamplePng(actor, "old-3.png");

		Instant expiredTime = Instant.now().minus(80, ChronoUnit.HOURS);
		jdbcClient.sql("UPDATE image SET received_at = :ts")
			.param("ts", OffsetDateTime.ofInstant(expiredTime, ZoneOffset.UTC))
			.update();

		jdbcClient.sql("UPDATE setting SET value = '2' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();

		int firstRun = unattachedImageCleanupUseCase.cleanExpiredUploads();
		assertThat(firstRun).isEqualTo(2);

		int remainingUncleaned = jdbcClient.sql("SELECT COUNT(*) FROM image WHERE cleaned_at IS NULL")
			.query(Integer.class)
			.single();
		assertThat(remainingUncleaned).isEqualTo(1);

		int secondRun = unattachedImageCleanupUseCase.cleanExpiredUploads();
		assertThat(secondRun).isEqualTo(1);

		Integer totalCleaned = jdbcClient.sql("SELECT COUNT(*) FROM image WHERE cleaned_at IS NOT NULL")
			.query(Integer.class)
			.single();
		assertThat(totalCleaned).isEqualTo(3);
		assertThat(List.of(upload1, upload2, upload3)).hasSize(3);
	}

	@Test
	void protectsAttachedAvatarWhileCleaningReplacedOldAvatar() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		AuthenticatedActor actor = new AuthenticatedActor(officerId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());

		UUID oldAvatarId = uploadSamplePng(actor, "old-avatar.png");
		UUID currentAvatarId = uploadSamplePng(actor, "current-avatar.png");

		jdbcClient.sql("UPDATE \"user\" SET avatar_image_id = :avatarId WHERE id = :userId")
			.param("avatarId", currentAvatarId)
			.param("userId", officerId)
			.update();

		Instant expiredTime = Instant.now().minus(80, ChronoUnit.HOURS);
		jdbcClient.sql("UPDATE image SET received_at = :ts")
			.param("ts", OffsetDateTime.ofInstant(expiredTime, ZoneOffset.UTC))
			.update();

		List<UUID> candidates = storageService.findExpiredUnattachedUploadIds(Instant.now().minus(72, ChronoUnit.HOURS), 50);
		assertThat(candidates).containsExactly(oldAvatarId);

		int cleaned = unattachedImageCleanupUseCase.cleanExpiredUploads();
		assertThat(cleaned).isEqualTo(1);

		Object oldCleanedAt = jdbcClient.sql("SELECT cleaned_at FROM image WHERE id = :id")
			.param("id", oldAvatarId)
			.query()
			.singleRow()
			.get("cleaned_at");
		Object currentCleanedAt = jdbcClient.sql("SELECT cleaned_at FROM image WHERE id = :id")
			.param("id", currentAvatarId)
			.query()
			.singleRow()
			.get("cleaned_at");
		assertThat(oldCleanedAt).isNotNull();
		assertThat(currentCleanedAt).isNull();
	}

	/**
	 * Schema guard against silent data loss: any incoming foreign key referencing {@code image(id)}
	 * must be listed here only after {@link StorageService#findExpiredUnattachedUploadIds} excludes it.
	 */
	@Test
	void imageSchemaHasNoUncheckedAttachmentColumnsOrIncomingForeignKeys() {
		List<String> columns = jdbcClient.sql("""
			SELECT column_name
			FROM information_schema.columns
			WHERE table_schema = 'public'
			  AND table_name = 'image'
			ORDER BY ordinal_position
			""")
			.query(String.class)
			.list();

		assertThat(columns)
			.as("New columns on `image` must be reviewed and excluded from unattached cleanup if they represent attachments")
			.containsExactlyInAnyOrderElementsOf(Set.of(
				"id", "storage_key", "uploader_id", "source", "content_type",
				"size_bytes", "width", "height", "captured_at", "lat", "lng",
				"received_at", "hidden_at", "purge_after", "cleaned_at"
			));

		List<String> incomingFks = jdbcClient.sql("""
			SELECT tc.table_name || '.' || kcu.column_name
			FROM information_schema.table_constraints tc
			JOIN information_schema.referential_constraints rc
			  ON tc.constraint_schema = rc.constraint_schema
			 AND tc.constraint_name = rc.constraint_name
			JOIN information_schema.constraint_column_usage ccu
			  ON rc.unique_constraint_schema = ccu.constraint_schema
			 AND rc.unique_constraint_name = ccu.constraint_name
			JOIN information_schema.key_column_usage kcu
			  ON tc.constraint_schema = kcu.constraint_schema
			 AND tc.constraint_name = kcu.constraint_name
			WHERE tc.constraint_type = 'FOREIGN KEY'
			  AND ccu.table_schema = 'public'
			  AND ccu.table_name = 'image'
			""")
			.query(String.class)
			.list();

		assertThat(incomingFks)
			.as("Any table referencing `image(id)` requires updating StorageService.findExpiredUnattachedUploadIds to filter out attached images")
			.containsExactlyInAnyOrder("user.avatar_image_id");
	}

	private UUID uploadSamplePng(AuthenticatedActor actor, String filename) throws Exception {
		BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.ORANGE);
		g.fillRect(0, 0, 32, 32);
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "png", out);
		MockMultipartFile file = new MockMultipartFile("file", filename, "image/png", out.toByteArray());
		return storageService.upload(actor, file, ImageSource.LIBRARY, null, null, null).uploadId();
	}
}
