package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.storage.StorageService;

class AdminAccountLockUseCaseTest {

	private static final Instant FIXED_NOW = Instant.parse("2026-12-20T06:00:00Z");
	private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
	private static final AuthenticatedActor ADMIN_ACTOR = new AuthenticatedActor(
		UUID.randomUUID(),
		Role.ADMIN,
		ClientType.WEB,
		UUID.randomUUID()
	);

	@Test
	void lockUserRejectsSelfLockWithoutTouchingDatabase() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, mock(StorageService.class), historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.lockUser(ADMIN_ACTOR, ADMIN_ACTOR.userId()))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.CANNOT_LOCK_SELF);

		verifyNoInteractions(userRepository, sessionService, notificationService, historyService);
	}

	@Test
	void lockUserRejectsMissingAndResidentAccounts() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID missingId = UUID.randomUUID();
		UUID residentId = UUID.randomUUID();
		when(userRepository.findRoleById(missingId)).thenReturn(Optional.empty());
		when(userRepository.findRoleById(residentId)).thenReturn(Optional.of(Role.RESIDENT));

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, mock(StorageService.class), historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.lockUser(ADMIN_ACTOR, missingId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		assertThatThrownBy(() -> useCase.lockUser(ADMIN_ACTOR, residentId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		verifyNoInteractions(sessionService, notificationService, historyService);
	}

	@Test
	void lockAndUnlockRejectInvalidStates() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID alreadyLockedId = UUID.randomUUID();
		UUID activeId = UUID.randomUUID();
		when(userRepository.findRoleById(alreadyLockedId)).thenReturn(Optional.of(Role.WARD_OFFICER));
		when(userRepository.findByIdForUpdate(alreadyLockedId))
			.thenReturn(Optional.of(new UserEntity(alreadyLockedId, Role.WARD_OFFICER, FIXED_NOW, null, "cb.locked", "Locked")));
		when(userRepository.findByIdForUpdate(activeId))
			.thenReturn(Optional.of(new UserEntity(activeId, Role.WARD_OFFICER, null, null, "cb.active", "Active")));

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, mock(StorageService.class), historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.lockUser(ADMIN_ACTOR, alreadyLockedId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.INVALID_STATE);

		assertThatThrownBy(() -> useCase.unlockUser(ADMIN_ACTOR, activeId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.INVALID_STATE);

		verifyNoInteractions(sessionService, notificationService, historyService);
	}

	@Test
	void lockUserRevokesSessionsDeviceTokensAndRecordsHistory() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID staffId = UUID.randomUUID();
		StorageService storageService = mock(StorageService.class);
		UUID avatarId = UUID.randomUUID();
		UserEntity staff = new UserEntity(staffId, Role.WARD_OFFICER, null, null, "cb.phuong", "Cán bộ Phường");
		staff.updateAvatarImageId(avatarId);
		when(userRepository.findRoleById(staffId)).thenReturn(Optional.of(Role.WARD_OFFICER));
		when(userRepository.findByIdForUpdate(staffId)).thenReturn(Optional.of(staff));
		when(credentialService.findCredential(staffId))
			.thenReturn(Optional.of(new CredentialSnapshot(staffId, "$argon2id$hash", false, 0, null)));
		when(storageService.createSignedUrl(avatarId)).thenReturn("/api/v1/files/" + avatarId + "?sig=ok");

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		AdminUserResponse response = useCase.lockUser(ADMIN_ACTOR, staffId);

		assertThat(response.locked()).isTrue();
		assertThat(response.lockedAt()).isEqualTo(FIXED_NOW);
		assertThat(response.mustChangePassword()).isFalse();
		assertThat(response.avatarUrl()).isEqualTo("/api/v1/files/" + avatarId + "?sig=ok");

		InOrder order = inOrder(userRepository, sessionService, notificationService, historyService);
		order.verify(userRepository).saveAndFlush(staff);
		order.verify(sessionService).revokeAllForUser(staffId);
		order.verify(notificationService).removeDeviceTokensForUser(staffId);
		order.verify(historyService).recordAccount(
			HistoryActor.user(ADMIN_ACTOR.userId()),
			new HistoryEventPayload.AccountLockedPayload(staffId, FIXED_NOW)
		);
	}

	@Test
	void unlockUserClearsLockedAtAndRecordsHistory() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID staffId = UUID.randomUUID();
		UserEntity staff = new UserEntity(staffId, Role.WARD_LEADER, FIXED_NOW, null, "ld.phuong", "Lãnh đạo Phường");
		when(userRepository.findByIdForUpdate(staffId)).thenReturn(Optional.of(staff));
		when(credentialService.findCredential(staffId)).thenReturn(Optional.empty());

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, mock(StorageService.class), historyService, FIXED_CLOCK
		);

		AdminUserResponse response = useCase.unlockUser(ADMIN_ACTOR, staffId);

		assertThat(response.locked()).isFalse();
		assertThat(response.lockedAt()).isNull();
		verify(userRepository).saveAndFlush(staff);
		verify(sessionService, never()).revokeAllForUser(staffId);
		verify(notificationService, never()).removeDeviceTokensForUser(staffId);
		verify(historyService).recordAccount(
			HistoryActor.user(ADMIN_ACTOR.userId()),
			new HistoryEventPayload.AccountUnlockedPayload(staffId)
		);
	}

	@Test
	void lockAdminGuardsLastActiveAdminWithAdvisoryLock() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID otherAdminId = UUID.randomUUID();
		UserEntity otherAdmin = new UserEntity(otherAdminId, Role.ADMIN, null, null, "admin.2", "Admin 2");
		when(userRepository.findRoleById(otherAdminId)).thenReturn(Optional.of(Role.ADMIN));
		when(userRepository.findByIdForUpdate(otherAdminId)).thenReturn(Optional.of(otherAdmin));
		when(credentialService.findCredential(otherAdminId)).thenReturn(Optional.empty());

		AdminAccountLockUseCase useCase = new AdminAccountLockUseCase(
			userRepository, credentialService, sessionService, notificationService,
			unitLookupReader, mock(StorageService.class), historyService, FIXED_CLOCK
		);

		// Reject when locking would leave zero active admins.
		when(userRepository.countByRoleAndLockedAtIsNull(Role.ADMIN)).thenReturn(1L);
		assertThatThrownBy(() -> useCase.lockUser(ADMIN_ACTOR, otherAdminId))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.INVALID_STATE);

		verify(userRepository).acquireAdminLockGuard();
		verify(userRepository, never()).saveAndFlush(otherAdmin);
		verifyNoInteractions(sessionService, notificationService, historyService);

		// Succeed when another active admin remains.
		when(userRepository.countByRoleAndLockedAtIsNull(Role.ADMIN)).thenReturn(2L);
		AdminUserResponse response = useCase.lockUser(ADMIN_ACTOR, otherAdminId);
		assertThat(response.locked()).isTrue();

		InOrder order = inOrder(userRepository, sessionService, notificationService, historyService);
		order.verify(userRepository).acquireAdminLockGuard();
		order.verify(userRepository).findByIdForUpdate(otherAdminId);
		order.verify(userRepository).countByRoleAndLockedAtIsNull(Role.ADMIN);
		order.verify(userRepository).saveAndFlush(otherAdmin);
		order.verify(sessionService).revokeAllForUser(otherAdminId);
		order.verify(notificationService).removeDeviceTokensForUser(otherAdminId);
		order.verify(historyService).recordAccount(
			HistoryActor.user(ADMIN_ACTOR.userId()),
			new HistoryEventPayload.AccountLockedPayload(otherAdminId, FIXED_NOW)
		);
	}
}
