package com.cfrms.api.modules.accounts;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.storage.ImageSource;
import com.cfrms.api.core.storage.StorageService;
import com.cfrms.api.core.storage.UploadResponse;

/**
 * Coordinates avatar upload (outside DB transactions) and avatar attachment/removal for
 * the four staff roles via {@code /api/v1/me/avatar} (Story 1.7).
 * Kept separate from {@code /api/v1/uploads/**} so {@code WARD_LEADER} can update their
 * own avatar while {@code /uploads/**} remains forbidden.
 */
@Service
public class UpdateMyAvatarUseCase {

	static final int AVATAR_MAX_DIMENSION = 512;

	private final StorageService storageService;
	private final UpdateMyAvatarCommitUseCase commitUseCase;

	UpdateMyAvatarUseCase(StorageService storageService, UpdateMyAvatarCommitUseCase commitUseCase) {
		this.storageService = storageService;
		this.commitUseCase = commitUseCase;
	}

	public MeResponse uploadAvatar(AuthenticatedActor actor, MultipartFile file) {
		Objects.requireNonNull(actor, "actor");
		if (actor.role() == Role.RESIDENT) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		UploadResponse uploaded = storageService.upload(
			actor, file, ImageSource.LIBRARY, null, null, null, null, AVATAR_MAX_DIMENSION
		);
		try {
			return commitUseCase.attachAvatar(actor, uploaded.uploadId());
		}
		catch (RuntimeException ex) {
			try {
				storageService.markCleanedIfUnattached(uploaded.uploadId());
			}
			catch (RuntimeException cleanupEx) {
				ex.addSuppressed(cleanupEx);
			}
			throw ex;
		}
	}

	public MeResponse deleteAvatar(AuthenticatedActor actor) {
		Objects.requireNonNull(actor, "actor");
		if (actor.role() == Role.RESIDENT) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		return commitUseCase.clearAvatar(actor);
	}
}
