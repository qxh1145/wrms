package com.cfrms.api.modules.accounts;

import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Transactional second half of {@link AdminResetPasswordUseCase} (Story 1.5). Runs only after
 * Argon2id hashing has finished outside the database transaction.
 */
@Service
public class AdminResetPasswordCommitUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;
	private final HistoryService historyService;

	AdminResetPasswordCommitUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		SessionService sessionService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService,
		HistoryService historyService
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
		this.historyService = historyService;
	}

	@Transactional
	public AdminUserResponse commitResetPassword(
		AuthenticatedActor actor,
		UUID userId,
		String encodedPasswordHash
	) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(userId, "userId");

		if (actor.userId().equals(userId)) {
			throw new BusinessException(
				ApiErrorCode.CONFLICT,
				"Không thể tự đặt lại mật khẩu của chính mình. Vui lòng dùng chức năng đổi mật khẩu."
			);
		}

		UserEntity user = userRepository.findByIdForUpdate(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));

		credentialService.resetPasswordHashAndRequireChange(user.getId(), encodedPasswordHash);
		sessionService.revokeAllForUser(user.getId());
		historyService.recordAccount(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.AccountPasswordResetPayload(user.getId(), true)
		);

		StaffUnitLookupReader.UnitInfo unit = user.getUnitId() == null
			? null
			: unitLookupReader.findById(user.getUnitId()).orElse(null);
		return AdminUserSupport.toResponse(
			user,
			unit,
			true,
			AdminUserSupport.resolveAvatarUrl(user.getAvatarImageId(), storageService)
		);
	}
}
