package com.cfrms.api.core.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.UUID;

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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class StorageCommandAndDownloadIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private StorageService storageService;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@BeforeEach
	void cleanTables() {
		jdbcTemplate.update("DELETE FROM image");
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void enforcesOwnershipAndUploadExpiredOnCommandCheck() throws Exception {
		UUID ownerId = authProbeSupport.insertUser(Role.RESIDENT);
		UUID otherUserId = authProbeSupport.insertUser(Role.RESIDENT);
		UUID uploadId = uploadTestImage(ownerId, Role.RESIDENT);

		storageService.requireOwnedActiveUpload(uploadId, ownerId);

		assertThatThrownBy(() -> storageService.requireOwnedActiveUpload(UUID.randomUUID(), ownerId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		assertThatThrownBy(() -> storageService.requireOwnedActiveUpload(uploadId, otherUserId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.FORBIDDEN);

		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.executeWithoutResult(status -> storageService.markCleaned(uploadId, Instant.now()));

		assertThatThrownBy(() -> storageService.requireOwnedActiveUpload(uploadId, ownerId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UPLOAD_EXPIRED);
	}

	@Test
	void signedDownloadWorksWithoutSessionRejectsTamperingAndGatesHiddenImagesBehindRevealFlag() throws Exception {
		UUID ownerId = authProbeSupport.insertUser(Role.RESIDENT);
		UUID imageId = uploadTestImage(ownerId, Role.RESIDENT);

		String signedUrl = storageService.createSignedUrl(imageId);
		assertThat(signedUrl).startsWith("/api/v1/files/" + imageId + "?");

		mockMvc.perform(get(signedUrl))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.IMAGE_JPEG))
			.andExpect(header().string(HttpHeaders.CACHE_CONTROL, org.hamcrest.Matchers.containsString("no-store")))
			.andExpect(header().string("X-Content-Type-Options", "nosniff"));

		mockMvc.perform(head(signedUrl))
			.andExpect(status().isOk());

		String tampered = signedUrl.substring(0, signedUrl.length() - 2) + "00";
		mockMvc.perform(get(tampered))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		mockMvc.perform(get(signedUrl.replace("reveal=0", "reveal=2")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.fields[0].field").value("reveal"));

		// Mark hidden -> normal signed URL is blocked (404), createSignedUrl(id) refuses, reveal=1 signed URL succeeds (200)
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		Instant now = Instant.now();
		tx.executeWithoutResult(status -> storageService.markHidden(imageId, now, now.plusSeconds(86400)));

		assertThatThrownBy(() -> storageService.createSignedUrl(imageId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		mockMvc.perform(get(signedUrl))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		String revealUrl = storageService.createRevealSignedUrl(imageId);
		mockMvc.perform(get(revealUrl))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.IMAGE_JPEG));

		// Mark cleaned -> even reveal URL returns 404
		tx.executeWithoutResult(status -> storageService.markCleaned(imageId, Instant.now()));
		mockMvc.perform(get(revealUrl))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}

	private UUID uploadTestImage(UUID userId, Role role) throws Exception {
		AuthenticatedActor actor = new AuthenticatedActor(userId, role, ClientType.MINI_APP, UUID.randomUUID());
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.RED);
		g.fillRect(0, 0, 16, 16);
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "jpg", out);
		MockMultipartFile file = new MockMultipartFile("file", "img.jpg", MediaType.IMAGE_JPEG_VALUE, out.toByteArray());
		return storageService.upload(actor, file, ImageSource.LIBRARY, null, null, null).uploadId();
	}
}
