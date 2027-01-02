package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Locks and unlocks staff accounts under a pessimistic row lock (Story 1.5).
 * Locking revokes all sessions and push device tokens atomically and records an {@code ACCOUNT} event.
 */
@Service
public class AdminAccountLockUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final NotificationService notificationService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;
	private final HistoryService historyService;
	private final Clock clock;

	AdminAccountLockUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		SessionService sessionService,
		NotificationService notificationService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService,
		HistoryService historyService,
		Clock clock
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.notificationService = notificationService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
		this.historyService = historyService;
		this.clock = clock;
	}

	@Transactional
	public AdminUserResponse lockUser(AuthenticatedActor actor, UUID userId) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(userId, "userId");

		if (actor.userId().equals(userId)) {
			throw new BusinessException(ApiErrorCode.CANNOT_LOCK_SELF, ApiErrorMessages.CANNOT_LOCK_SELF);
		}

		Role targetRole = userRepository.findRoleById(userId)
			.filter(candidate -> candidate != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));
		if (targetRole == Role.ADMIN) {
			userRepository.acquireAdminLockGuard();
		}

		UserEntity user = loadStaffUserForUpdate(userId);
		if (user.getLockedAt() != null) {
			throw new BusinessException(ApiErrorCode.INVALID_STATE, "Tài khoản đã bị khóa.");
		}
		if (user.getRole() == Role.ADMIN && userRepository.countByRoleAndLockedAtIsNull(Role.ADMIN) <= 1) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Không thể khóa tài khoản Admin đang hoạt động cuối cùng."
			);
		}

		Instant lockedAt = Instant.now(clock);
		user.lockAt(lockedAt);
		userRepository.saveAndFlush(user);
		sessionService.revokeAllForUser(user.getId());
		notificationService.removeDeviceTokensForUser(user.getId());
		historyService.recordAccount(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.AccountLockedPayload(user.getId(), lockedAt)
		);

		return buildResponse(user);
	}

	@Transactional
	public AdminUserResponse unlockUser(AuthenticatedActor actor, UUID userId) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(userId, "userId");

		UserEntity user = loadStaffUserForUpdate(userId);
		if (user.getLockedAt() == null) {
			throw new BusinessException(
				ApiErrorCode.INVALID_STATE,
				"Tài khoản đang hoạt động, không ở trạng thái bị khóa."
			);
		}

		user.unlock();
		userRepository.saveAndFlush(user);
		historyService.recordAccount(
			HistoryActor.user(actor.userId()),
			new HistoryEventPayload.AccountUnlockedPayload(user.getId())
		);

		return buildResponse(user);
	}

	private UserEntity loadStaffUserForUpdate(UUID userId) {
		return userRepository.findByIdForUpdate(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));
	}

	private AdminUserResponse buildResponse(UserEntity user) {
		StaffUnitLookupReader.UnitInfo unit = user.getUnitId() == null
			? null
			: unitLookupReader.findById(user.getUnitId()).orElse(null);
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return AdminUserSupport.toResponse(
			user,
			unit,
			mustChangePassword,
			AdminUserSupport.resolveAvatarUrl(user.getAvatarImageId(), storageService)
		);
	}
}
