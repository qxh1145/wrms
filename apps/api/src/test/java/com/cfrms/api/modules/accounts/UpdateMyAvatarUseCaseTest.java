package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.storage.ImageSource;
import com.cfrms.api.core.storage.StorageService;
import com.cfrms.api.core.storage.UploadResponse;

class UpdateMyAvatarUseCaseTest {

	@Test
	void uploadAvatarRunsOutsideTransactionAndRejectsResident() throws Exception {
		assertThat(UpdateMyAvatarUseCase.class.isAnnotationPresent(Transactional.class)).isFalse();
		assertThat(
			UpdateMyAvatarUseCase.class
				.getMethod("uploadAvatar", AuthenticatedActor.class, org.springframework.web.multipart.MultipartFile.class)
				.isAnnotationPresent(Transactional.class)
		).isFalse();

		StorageService storageService = mock(StorageService.class);
		UpdateMyAvatarCommitUseCase commitUseCase = mock(UpdateMyAvatarCommitUseCase.class);
		UpdateMyAvatarUseCase useCase = new UpdateMyAvatarUseCase(storageService, commitUseCase);

		AuthenticatedActor resident = new AuthenticatedActor(UUID.randomUUID(), Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[] { 1, 2, 3 });

		assertThatThrownBy(() -> useCase.uploadAvatar(resident, file))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.FORBIDDEN);
		assertThatThrownBy(() -> useCase.deleteAvatar(resident))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.FORBIDDEN);
		verifyNoInteractions(storageService, commitUseCase);

		AuthenticatedActor leader = new AuthenticatedActor(UUID.randomUUID(), Role.WARD_LEADER, ClientType.WEB, UUID.randomUUID());
		UUID uploadId = UUID.randomUUID();
		when(storageService.upload(
			leader, file, ImageSource.LIBRARY, null, null, null, null, UpdateMyAvatarUseCase.AVATAR_MAX_DIMENSION
		))
			.thenReturn(new UploadResponse(uploadId));
		MeResponse expected = new MeResponse(
			leader.userId(), "leader", "Lãnh đạo", Role.WARD_LEADER, false,
			null, null, null, null, null, null, null, "/api/v1/files/" + uploadId + "?sig=abc", null
		);
		when(commitUseCase.attachAvatar(leader, uploadId)).thenReturn(expected);

		assertThat(useCase.uploadAvatar(leader, file)).isEqualTo(expected);
		verify(storageService).upload(
			leader, file, ImageSource.LIBRARY, null, null, null, null, UpdateMyAvatarUseCase.AVATAR_MAX_DIMENSION
		);
	}

	@Test
	void commitUseCaseAttachesAndClearsAvatarAndRecordsHistoryWithoutPii() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UUID imageId = UUID.randomUUID();
		UserEntity leader = new UserEntity(userId, Role.WARD_LEADER, null, null, "leader", "Lãnh đạo");
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(leader));
		when(credentialService.findCredential(userId)).thenReturn(Optional.empty());
		when(storageService.createSignedUrl(imageId)).thenReturn("/api/v1/files/" + imageId + "?sig=1");

		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.WARD_LEADER, ClientType.WEB, UUID.randomUUID());
		UpdateMyAvatarCommitUseCase commit = new UpdateMyAvatarCommitUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService
		);

		MeResponse attached = commit.attachAvatar(actor, imageId);
		assertThat(attached.avatarUrl()).isEqualTo("/api/v1/files/" + imageId + "?sig=1");
		assertThat(leader.getAvatarImageId()).isEqualTo(imageId);
		verify(storageService).requireOwnedActiveUploadForUpdate(imageId, userId);
		verify(historyService).recordAccount(
			HistoryActor.user(userId),
			new HistoryEventPayload.AccountProfileUpdatedPayload(userId, List.of("avatar"))
		);

		MeResponse cleared = commit.clearAvatar(actor);
		assertThat(cleared.avatarUrl()).isNull();
		assertThat(leader.getAvatarImageId()).isNull();
		verify(historyService, org.mockito.Mockito.times(2)).recordAccount(
			HistoryActor.user(userId),
			new HistoryEventPayload.AccountProfileUpdatedPayload(userId, List.of("avatar"))
		);

		// Locked user rejected after non-transactional upload.
		leader.lockAt(java.time.Instant.now());
		assertThatThrownBy(() -> commit.attachAvatar(actor, imageId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
	}

	@Test
	void uploadAvatarCleansUpUploadedImageWhenAttachFailsAndSuppressesCleanupErrors() {
		StorageService storageService = mock(StorageService.class);
		UpdateMyAvatarCommitUseCase commitUseCase = mock(UpdateMyAvatarCommitUseCase.class);
		UpdateMyAvatarUseCase useCase = new UpdateMyAvatarUseCase(storageService, commitUseCase);

		AuthenticatedActor officer = new AuthenticatedActor(UUID.randomUUID(), Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());
		MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[] { 1, 2, 3 });
		UUID uploadId = UUID.randomUUID();
		when(storageService.upload(
			officer, file, ImageSource.LIBRARY, null, null, null, null, UpdateMyAvatarUseCase.AVATAR_MAX_DIMENSION
		))
			.thenReturn(new UploadResponse(uploadId));
		BusinessException attachFailure = new BusinessException(ApiErrorCode.UNAUTHENTICATED, "locked");
		when(commitUseCase.attachAvatar(officer, uploadId)).thenThrow(attachFailure);

		assertThatThrownBy(() -> useCase.uploadAvatar(officer, file)).isSameAs(attachFailure);
		verify(storageService).markCleanedIfUnattached(uploadId);

		// Cleanup failure must not mask the original attach exception.
		UUID secondUploadId = UUID.randomUUID();
		IllegalStateException cleanupFailure = new IllegalStateException("cleanup boom");
		when(storageService.upload(
			officer, file, ImageSource.LIBRARY, null, null, null, null, UpdateMyAvatarUseCase.AVATAR_MAX_DIMENSION
		))
			.thenReturn(new UploadResponse(secondUploadId));
		when(commitUseCase.attachAvatar(officer, secondUploadId)).thenThrow(attachFailure);
		org.mockito.Mockito.doThrow(cleanupFailure).when(storageService).markCleanedIfUnattached(secondUploadId);

		assertThatThrownBy(() -> useCase.uploadAvatar(officer, file))
			.isSameAs(attachFailure)
			.satisfies(ex -> assertThat(ex.getSuppressed()).contains(cleanupFailure));
	}
}
