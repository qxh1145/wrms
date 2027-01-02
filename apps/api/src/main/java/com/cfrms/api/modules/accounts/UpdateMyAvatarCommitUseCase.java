package com.cfrms.api.modules.accounts;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Short transactional commit step for attaching or clearing {@code "user".avatar_image_id}
 * after image validation and disk write complete outside DB transactions (Story 1.7).
 */
@Service
class UpdateMyAvatarCommitUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;
	private final HistoryService historyService;

	UpdateMyAvatarCommitUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService,
		HistoryService historyService
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
		this.historyService = historyService;
	}

	@Transactional
	public MeResponse attachAvatar(AuthenticatedActor actor, UUID uploadId) {
		UserEntity user = loadStaffForUpdate(actor);
		storageService.requireOwnedActiveUploadForUpdate(uploadId, actor.userId());
		if (!Objects.equals(user.getAvatarImageId(), uploadId)) {
			user.updateAvatarImageId(uploadId);
			userRepository.saveAndFlush(user);
			historyService.recordAccount(
				HistoryActor.user(actor.userId()),
				new HistoryEventPayload.AccountProfileUpdatedPayload(user.getId(), List.of("avatar"))
			);
		}
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return AdminUserSupport.toMeResponse(user, mustChangePassword, unitLookupReader, storageService);
	}

	@Transactional
	public MeResponse clearAvatar(AuthenticatedActor actor) {
		UserEntity user = loadStaffForUpdate(actor);
		if (user.getAvatarImageId() != null) {
			user.updateAvatarImageId(null);
			userRepository.saveAndFlush(user);
			historyService.recordAccount(
				HistoryActor.user(actor.userId()),
				new HistoryEventPayload.AccountProfileUpdatedPayload(user.getId(), List.of("avatar"))
			);
		}
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return AdminUserSupport.toMeResponse(user, mustChangePassword, unitLookupReader, storageService);
	}

	private UserEntity loadStaffForUpdate(AuthenticatedActor actor) {
		Objects.requireNonNull(actor, "actor");
		UserEntity user = userRepository.findByIdForUpdate(actor.userId())
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));
		if (user.getLockedAt() != null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		if (user.getRole() == Role.RESIDENT) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		return user;
	}
}
