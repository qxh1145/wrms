package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.storage.StorageService;

class AdminUpdateUserUseCaseTest {

	private static final AuthenticatedActor ADMIN_ACTOR = new AuthenticatedActor(
		UUID.randomUUID(),
		Role.ADMIN,
		ClientType.WEB,
		UUID.randomUUID()
	);

	@Test
	void updateUserRecordsAccountUpdatedHistoryWithOldAndNewValues() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UUID oldUnitId = UUID.randomUUID();
		UUID newUnitId = UUID.randomUUID();
		UserEntity user = new UserEntity(
			userId,
			Role.TASK_ASSIGNEE,
			null,
			null,
			"cb.ktht",
			"Tên Cũ",
			oldUnitId,
			"Chuyên viên"
		);
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
		when(unitLookupReader.findByIdForShare(newUnitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(newUnitId, "VHXH", "Phòng VHXH", true, false)));
		when(credentialService.findCredential(userId))
			.thenReturn(Optional.of(new CredentialSnapshot(userId, "$argon2id$hash", true, 0, null)));

		AdminUpdateUserUseCase useCase = new AdminUpdateUserUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService
		);

		AdminUserResponse response = useCase.updateUser(
			ADMIN_ACTOR,
			userId,
			new AdminUpdateUserRequest("  Tên Mới  ", newUnitId, "  Trưởng phòng  ")
		);

		assertThat(response.fullName()).isEqualTo("Tên Mới");
		assertThat(response.unitId()).isEqualTo(newUnitId);
		assertThat(response.unitCode()).isEqualTo("VHXH");
		assertThat(response.position()).isEqualTo("Trưởng phòng");
		assertThat(response.mustChangePassword()).isTrue();
		verify(userRepository).saveAndFlush(user);

		ArgumentCaptor<HistoryActor> actorCaptor = ArgumentCaptor.forClass(HistoryActor.class);
		ArgumentCaptor<HistoryEventPayload> payloadCaptor = ArgumentCaptor.forClass(HistoryEventPayload.class);
		verify(historyService).recordAccount(actorCaptor.capture(), payloadCaptor.capture());

		assertThat(actorCaptor.getValue()).isEqualTo(HistoryActor.user(ADMIN_ACTOR.userId()));
		assertThat(payloadCaptor.getValue()).isEqualTo(
			new HistoryEventPayload.AccountUpdatedPayload(
				userId,
				"Tên Cũ",
				"Tên Mới",
				oldUnitId,
				newUnitId,
				"Chuyên viên",
				"Trưởng phòng"
			)
		);
	}

	@Test
	void updateUserAllowsKeepingUnchangedHiddenUnitButRejectsSwitchingToHiddenUnitAndSkipsNoOpHistory() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UUID hiddenUnitId = UUID.randomUUID();
		UUID otherHiddenUnitId = UUID.randomUUID();
		UserEntity user = new UserEntity(
			userId,
			Role.TASK_ASSIGNEE,
			null,
			null,
			"cb.hidden",
			"Tên Ban Đầu",
			hiddenUnitId
		);
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
		when(unitLookupReader.findByIdForShare(hiddenUnitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(hiddenUnitId, "OLD", "Đơn vị ẩn", true, true)));
		when(unitLookupReader.findByIdForShare(otherHiddenUnitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(otherHiddenUnitId, "OLD2", "Đơn vị ẩn 2", true, true)));
		when(credentialService.findCredential(userId)).thenReturn(Optional.empty());

		AdminUpdateUserUseCase useCase = new AdminUpdateUserUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService
		);

		// No-op update (same trimmed fullName, same hidden unitId, blank position) succeeds without saving or recording history.
		AdminUserResponse noOpResponse = useCase.updateUser(
			ADMIN_ACTOR,
			userId,
			new AdminUpdateUserRequest("  Tên Ban Đầu  ", hiddenUnitId, "   ")
		);
		assertThat(noOpResponse.fullName()).isEqualTo("Tên Ban Đầu");
		assertThat(noOpResponse.unitId()).isEqualTo(hiddenUnitId);
		assertThat(noOpResponse.position()).isNull();
		verify(userRepository, never()).saveAndFlush(any());
		verifyNoInteractions(historyService);

		// Editing fullName while keeping unchanged hidden unitId succeeds and records ACCOUNT_UPDATED.
		AdminUserResponse renamedResponse = useCase.updateUser(
			ADMIN_ACTOR,
			userId,
			new AdminUpdateUserRequest("Tên Đã Sửa", hiddenUnitId, null)
		);
		assertThat(renamedResponse.fullName()).isEqualTo("Tên Đã Sửa");
		assertThat(renamedResponse.unitId()).isEqualTo(hiddenUnitId);
		verify(userRepository).saveAndFlush(user);
		verify(historyService).recordAccount(
			HistoryActor.user(ADMIN_ACTOR.userId()),
			new HistoryEventPayload.AccountUpdatedPayload(
				userId,
				"Tên Ban Đầu",
				"Tên Đã Sửa",
				hiddenUnitId,
				hiddenUnitId,
				null,
				null
			)
		);

		// Switching TO a different hidden unit is still rejected.
		assertThatThrownBy(() -> useCase.updateUser(
			ADMIN_ACTOR,
			userId,
			new AdminUpdateUserRequest("Tên Đã Sửa", otherHiddenUnitId, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field").containsExactly("unitId");
			});

		// Omitting fullName and unitId updates position only while preserving fullName and hidden unitId.
		when(unitLookupReader.findById(hiddenUnitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(hiddenUnitId, "OLD", "Đơn vị ẩn", true, true)));
		AdminUpdateUserRequest positionOnly = new AdminUpdateUserRequest();
		positionOnly.setPosition("  Phó phòng  ");
		AdminUserResponse positionUpdated = useCase.updateUser(ADMIN_ACTOR, userId, positionOnly);
		assertThat(positionUpdated.fullName()).isEqualTo("Tên Đã Sửa");
		assertThat(positionUpdated.unitId()).isEqualTo(hiddenUnitId);
		assertThat(positionUpdated.unitCode()).isEqualTo("OLD");
		assertThat(positionUpdated.position()).isEqualTo("Phó phòng");
		verify(historyService).recordAccount(
			HistoryActor.user(ADMIN_ACTOR.userId()),
			new HistoryEventPayload.AccountUpdatedPayload(
				userId,
				"Tên Đã Sửa",
				"Tên Đã Sửa",
				hiddenUnitId,
				hiddenUnitId,
				null,
				"Phó phòng"
			)
		);

		// When unitId is omitted and lookup returns empty, response unit fields are all null consistently
		// while the entity's stored unitId remains preserved.
		when(unitLookupReader.findById(hiddenUnitId)).thenReturn(Optional.empty());
		AdminUpdateUserRequest positionOnlyMissingUnit = new AdminUpdateUserRequest();
		positionOnlyMissingUnit.setPosition("Trưởng nhóm");
		AdminUserResponse missingUnitResponse = useCase.updateUser(ADMIN_ACTOR, userId, positionOnlyMissingUnit);
		assertThat(missingUnitResponse.unitId()).isNull();
		assertThat(missingUnitResponse.unitCode()).isNull();
		assertThat(missingUnitResponse.unitName()).isNull();
		assertThat(missingUnitResponse.position()).isEqualTo("Trưởng nhóm");
		assertThat(user.getUnitId()).isEqualTo(hiddenUnitId);

		// Explicit null fullName or explicit null unitId on TASK_ASSIGNEE still fail validation.
		AdminUpdateUserRequest nullFields = new AdminUpdateUserRequest();
		nullFields.setFullName(null);
		nullFields.setUnitId(null);
		assertThatThrownBy(() -> useCase.updateUser(ADMIN_ACTOR, userId, nullFields))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field").containsExactlyInAnyOrder("fullName", "unitId");
			});
	}
}
