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
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.storage.ImageSource;
import com.cfrms.api.core.storage.StorageProperties;
import com.cfrms.api.core.storage.StorageService;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest(properties = {
	"cfrms.maintenance.run-purge-and-exit=true"
})
class PurgeMaintenanceRunnerIT {

	@Autowired
	private PurgeMaintenanceRunner purgeMaintenanceRunner;

	@Autowired
	private StorageService storageService;

	@Autowired
	private StorageProperties storageProperties;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcConnectionDetails jdbcConnectionDetails;

	@BeforeEach
	@AfterEach
	void cleanTables() {
		jdbcClient.sql("DELETE FROM job_run").update();
		jdbcClient.sql("DELETE FROM idempotency_key").update();
		jdbcClient.sql("DELETE FROM image").update();
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void purgesAllFourExpiredCategoriesWhilePreservingNonExpiredRecords() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-purge-runner");
		AuthenticatedActor actor = new AuthenticatedActor(residentId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());

		UUID duePurgeImageId = uploadSamplePng(actor, "due-purge.png");
		UUID futurePurgeImageId = uploadSamplePng(actor, "future-purge.png");
		UUID oldUnattachedImageId = uploadSamplePng(actor, "old-unattached.png");
		UUID freshUnattachedImageId = uploadSamplePng(actor, "fresh-unattached.png");

		Path duePurgePath = resolveStoragePath(duePurgeImageId);
		Path futurePurgePath = resolveStoragePath(futurePurgeImageId);
		Path oldUnattachedPath = resolveStoragePath(oldUnattachedImageId);
		Path freshUnattachedPath = resolveStoragePath(freshUnattachedImageId);

		Instant past = Instant.now().minus(1, ChronoUnit.DAYS);
		Instant future = Instant.now().plus(30, ChronoUnit.DAYS);
		jdbcClient.sql("UPDATE image SET hidden_at = :hiddenAt, purge_after = :purgeAfter WHERE id = :id")
			.param("hiddenAt", OffsetDateTime.ofInstant(past.minus(90, ChronoUnit.DAYS), ZoneOffset.UTC))
			.param("purgeAfter", OffsetDateTime.ofInstant(past, ZoneOffset.UTC))
			.param("id", duePurgeImageId)
			.update();
		jdbcClient.sql("UPDATE image SET hidden_at = :hiddenAt, purge_after = :purgeAfter WHERE id = :id")
			.param("hiddenAt", OffsetDateTime.ofInstant(past, ZoneOffset.UTC))
			.param("purgeAfter", OffsetDateTime.ofInstant(future, ZoneOffset.UTC))
			.param("id", futurePurgeImageId)
			.update();
		// Push oldUnattachedImageId beyond unattached_upload_ttl_hours (72h default).
		jdbcClient.sql("UPDATE image SET received_at = :receivedAt WHERE id = :id")
			.param("receivedAt", OffsetDateTime.ofInstant(Instant.now().minus(73, ChronoUnit.HOURS), ZoneOffset.UTC))
			.param("id", oldUnattachedImageId)
			.update();

		CreatedSession activeSession = authProbeSupport.createSession(residentId, Role.RESIDENT);
		CreatedSession expiredSession = authProbeSupport.createSession(residentId, Role.RESIDENT);
		authProbeSupport.setSessionExpiresAt(expiredSession.sessionId(), past);

		UUID expiredKeyId = insertIdempotencyKey(residentId, "expired-idem", Instant.now().minus(8, ChronoUnit.DAYS));
		UUID freshKeyId = insertIdempotencyKey(residentId, "fresh-idem", Instant.now().minus(1, ChronoUnit.HOURS));

		purgeMaintenanceRunner.run(new DefaultApplicationArguments());

		assertThat(isImageCleaned(duePurgeImageId)).isTrue();
		assertThat(isImageCleaned(oldUnattachedImageId)).isTrue();
		assertThat(isImageCleaned(futurePurgeImageId)).isFalse();
		assertThat(isImageCleaned(freshUnattachedImageId)).isFalse();

		assertThat(Files.exists(duePurgePath)).isFalse();
		assertThat(Files.exists(oldUnattachedPath)).isFalse();
		assertThat(Files.isRegularFile(futurePurgePath)).isTrue();
		assertThat(Files.isRegularFile(freshUnattachedPath)).isTrue();

		assertThat(authProbeSupport.sessionExists(expiredSession.sessionId())).isFalse();
		assertThat(authProbeSupport.sessionExists(activeSession.sessionId())).isTrue();

		List<UUID> remainingKeys = jdbcClient.sql("SELECT id FROM idempotency_key")
			.query(UUID.class)
			.list();
		assertThat(remainingKeys).containsExactly(freshKeyId).doesNotContain(expiredKeyId);
	}

	@Test
	void failsFastWhenAdvisoryLockCannotBeAcquired() throws Exception {
		CountDownLatch lockAcquired = new CountDownLatch(1);
		CountDownLatch releaseLock = new CountDownLatch(1);
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
			Future<Void> holder = executor.submit(() -> {
				tx.executeWithoutResult(status -> {
					jdbcClient.sql("SELECT pg_advisory_xact_lock(:lockId)")
						.param("lockId", JobAdvisoryLock.EXPIRED_IMAGE_PURGE.lockId())
						.query(Object.class)
						.single();
					lockAcquired.countDown();
					try {
						if (!releaseLock.await(10, TimeUnit.SECONDS)) {
							throw new IllegalStateException("Timed out waiting to release advisory lock");
						}
					}
					catch (InterruptedException ex) {
						Thread.currentThread().interrupt();
						throw new IllegalStateException(ex);
					}
				});
				return null;
			});

			assertThat(lockAcquired.await(5, TimeUnit.SECONDS)).isTrue();
			try {
				assertThatThrownBy(() -> purgeMaintenanceRunner.run(new DefaultApplicationArguments()))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("advisory lock");
			}
			finally {
				releaseLock.countDown();
			}
			holder.get(5, TimeUnit.SECONDS);
		}
	}

	@Test
	void bootsWithWebApplicationTypeNoneAndRunsPurgeBeforeExit(@TempDir Path tempStorageDir) {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-none-boot");
		CreatedSession expiredSession = authProbeSupport.createSession(residentId, Role.RESIDENT);
		authProbeSupport.setSessionExpiresAt(expiredSession.sessionId(), Instant.now().minus(1, ChronoUnit.HOURS));

		try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("test")
			.run(
				"--cfrms.jobs.enabled=false",
				"--cfrms.maintenance.run-purge-and-exit=true",
				"--cfrms.storage.root-dir=" + tempStorageDir.toAbsolutePath(),
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			assertThat(ctx.isActive()).isTrue();
			assertThat(ctx.getBeansOfType(PurgeMaintenanceRunner.class)).isNotEmpty();
		}

		assertThat(authProbeSupport.sessionExists(expiredSession.sessionId())).isFalse();
	}

	private Path resolveStoragePath(UUID imageId) {
		String key = jdbcClient.sql("SELECT storage_key FROM image WHERE id = :id")
			.param("id", imageId)
			.query(String.class)
			.single();
		return storageProperties.rootDir().toAbsolutePath().normalize().resolve(key);
	}

	private boolean isImageCleaned(UUID imageId) {
		OffsetDateTime cleanedAt = jdbcClient.sql("SELECT cleaned_at FROM image WHERE id = :id")
			.param("id", imageId)
			.query(OffsetDateTime.class)
			.optional()
			.orElse(null);
		return cleanedAt != null;
	}

	private UUID insertIdempotencyKey(UUID accountId, String key, Instant createdAt) {
		UUID id = UUID.randomUUID();
		jdbcClient.sql("""
			INSERT INTO idempotency_key (id, account_id, command_name, idempotency_key, request_hash, resource_id, created_at)
			VALUES (:id, :accountId, 'PURGE_TEST_CMD', :key, 'hash', :resId, :createdAt)
			""")
			.param("id", id)
			.param("accountId", accountId)
			.param("key", key)
			.param("resId", UUID.randomUUID())
			.param("createdAt", OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC))
			.update();
		return id;
	}

	private UUID uploadSamplePng(AuthenticatedActor actor, String filename) throws Exception {
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.setColor(Color.BLUE);
		g.fillRect(0, 0, 16, 16);
		g.dispose();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		MockMultipartFile file = new MockMultipartFile("file", filename, "image/png", baos.toByteArray());
		return storageService.upload(actor, file, ImageSource.LIBRARY, null, null, null, null).uploadId();
	}
}
