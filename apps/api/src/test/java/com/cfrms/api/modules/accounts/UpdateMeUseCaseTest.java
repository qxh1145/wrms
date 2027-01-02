package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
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

class UpdateMeUseCaseTest {

	private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-25T14:00:00Z"), ZoneOffset.UTC);

	@Test
	void staffUpdateValidatesFieldsNormalizesBlanksAndRecordsOnlyChangedFieldNames() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UUID unitId = UUID.randomUUID();
		UserEntity user = new UserEntity(userId, Role.TASK_ASSIGNEE, null, null, "cb.ktht", "Tên Cũ", unitId, "Chuyên viên");
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
		when(unitLookupReader.findById(unitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(unitId, "KTHTDT", "Phòng KTHTDT", true, false)));
		when(credentialService.findCredential(userId))
			.thenReturn(Optional.of(new CredentialSnapshot(userId, "$argon2id$hash", false, 0, null)));

		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.TASK_ASSIGNEE, ClientType.MOBILE, UUID.randomUUID());
		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		UpdateMeRequest req = new UpdateMeRequest("  Nguyễn Văn Mới  ", 1990, " +84 90 123 4567 ", " canbo@hoaxuan.gov.vn ");
		assertThat(req.toString())
			.doesNotContain("Nguyễn Văn Mới")
			.doesNotContain("1990")
			.doesNotContain("90 123")
			.doesNotContain("canbo@hoaxuan.gov.vn");

		MeResponse updated = useCase.updateMe(actor, req);
		assertThat(updated.fullName()).isEqualTo("Nguyễn Văn Mới");
		assertThat(updated.yearOfBirth()).isEqualTo(1990);
		assertThat(updated.phone()).isEqualTo("+84 90 123 4567");
		assertThat(updated.email()).isEqualTo("canbo@hoaxuan.gov.vn");
		assertThat(updated.unitId()).isEqualTo(unitId);
		assertThat(updated.unitCode()).isEqualTo("KTHTDT");
		assertThat(updated.position()).isEqualTo("Chuyên viên");

		ArgumentCaptor<HistoryEventPayload> captor = ArgumentCaptor.forClass(HistoryEventPayload.class);
		verify(historyService).recordAccount(org.mockito.ArgumentMatchers.eq(HistoryActor.user(userId)), captor.capture());
		assertThat(captor.getValue()).isEqualTo(
			new HistoryEventPayload.AccountProfileUpdatedPayload(userId, List.of("fullName", "yearOfBirth", "phone", "email"))
		);

		// Whitespace-only optional fields clear to null.
		MeResponse cleared = useCase.updateMe(actor, new UpdateMeRequest("Nguyễn Văn Mới", null, "   ", "  "));
		assertThat(cleared.yearOfBirth()).isNull();
		assertThat(cleared.phone()).isNull();
		assertThat(cleared.email()).isNull();

		// No-op skips save and history.
		verify(userRepository, org.mockito.Mockito.times(2)).saveAndFlush(user);
		useCase.updateMe(actor, new UpdateMeRequest("  Nguyễn Văn Mới  ", null, null, null));
		verify(userRepository, org.mockito.Mockito.times(2)).saveAndFlush(user);

		// Omitted optional fields preserve existing DB values.
		useCase.updateMe(actor, new UpdateMeRequest("Nguyễn Văn Mới", 1995, "(024) 1234567", "a@hoaxuan.gov.vn"));
		MeResponse preserved = useCase.updateMe(actor, UpdateMeRequest.withFullNameOnly("Nguyễn Văn Tên Khác"));
		assertThat(preserved.fullName()).isEqualTo("Nguyễn Văn Tên Khác");
		assertThat(preserved.yearOfBirth()).isEqualTo(1995);
		assertThat(preserved.phone()).isEqualTo("(024) 1234567");
		assertThat(preserved.email()).isEqualTo("a@hoaxuan.gov.vn");

		// Omitted fullName preserves existing fullName and records only the changed field.
		UpdateMeRequest phoneOnly = new UpdateMeRequest();
		phoneOnly.setPhone("0909888777");
		assertThat(phoneOnly.toString())
			.contains("fullName=<omitted>")
			.doesNotContain("0909888777");
		MeResponse phoneUpdated = useCase.updateMe(actor, phoneOnly);
		assertThat(phoneUpdated.fullName()).isEqualTo("Nguyễn Văn Tên Khác");
		assertThat(phoneUpdated.yearOfBirth()).isEqualTo(1995);
		assertThat(phoneUpdated.phone()).isEqualTo("0909888777");
		assertThat(phoneUpdated.email()).isEqualTo("a@hoaxuan.gov.vn");
		ArgumentCaptor<HistoryEventPayload> lastCaptor = ArgumentCaptor.forClass(HistoryEventPayload.class);
		verify(historyService, org.mockito.Mockito.times(5))
			.recordAccount(org.mockito.ArgumentMatchers.eq(HistoryActor.user(userId)), lastCaptor.capture());
		assertThat(lastCaptor.getValue()).isEqualTo(
			new HistoryEventPayload.AccountProfileUpdatedPayload(userId, List.of("phone"))
		);

		// Empty PATCH is a no-op; explicit null fullName fails validation.
		verify(userRepository, org.mockito.Mockito.times(5)).saveAndFlush(user);
		useCase.updateMe(actor, new UpdateMeRequest());
		verify(userRepository, org.mockito.Mockito.times(5)).saveAndFlush(user);
		UpdateMeRequest nullFullName = new UpdateMeRequest();
		nullFullName.setFullName(null);
		assertThatThrownBy(() -> useCase.updateMe(actor, nullFullName))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("fullName"));
	}

	@Test
	void staffPhoneEmailBoundsAndBrokenAvatarFallbackWork() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UUID brokenAvatarId = UUID.randomUUID();
		UserEntity user = new UserEntity(userId, Role.WARD_OFFICER, null, null, "officer", "Cán bộ");
		user.updateAvatarImageId(brokenAvatarId);
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
		when(storageService.createSignedUrl(brokenAvatarId))
			.thenThrow(new BusinessException(ApiErrorCode.NOT_FOUND, "missing"));

		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());
		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cán bộ", 1990, "(024 1234567", "a".repeat(65) + "@example.com")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactlyInAnyOrder("phone", "email"));

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cán bộ", 1990, "0901234567-", null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("phone"));

		MeResponse recovered = useCase.updateMe(actor, UpdateMeRequest.withFullNameOnly("Cán bộ Mới"));
		assertThat(recovered.avatarUrl()).isNull();

		// Malformed email/phone report invalid format instead of misleading max-length messages; over-length reports max length.
		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cán bộ", 1990, "0901234567-", "foo@bar")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields())
				.extracting("field", "message")
				.containsExactlyInAnyOrder(
					org.assertj.core.groups.Tuple.tuple("phone", "Số điện thoại không hợp lệ."),
					org.assertj.core.groups.Tuple.tuple("email", "Email không hợp lệ.")
				));

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cán bộ", 1990, "0".repeat(21), "a".repeat(250) + "@b.co")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields())
				.extracting("field", "message")
				.containsExactlyInAnyOrder(
					org.assertj.core.groups.Tuple.tuple("phone", "Số điện thoại tối đa 20 ký tự."),
					org.assertj.core.groups.Tuple.tuple("email", "Email tối đa 254 ký tự.")
				));

		// Non-BusinessException signing failure still falls back to avatarUrl=null instead of failing the response.
		org.mockito.Mockito.doThrow(new IllegalStateException("Failed to compute HMAC-SHA256 signature"))
			.when(storageService).createSignedUrl(brokenAvatarId);
		MeResponse recoveredFromSigningError = useCase.updateMe(
			actor,
			UpdateMeRequest.withFullNameOnly("Cán bộ Mới 2")
		);
		assertThat(recoveredFromSigningError.avatarUrl()).isNull();
	}

	@Test
	void staffInvalidFieldsReturnAllErrorsWithoutSaving() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity(userId, Role.WARD_LEADER, null, null, "leader", "Lãnh đạo");
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(user));
		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.WARD_LEADER, ClientType.WEB, UUID.randomUUID());
		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("   ", 2027, "abc", "bad..email@example.com")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("fullName", "yearOfBirth", "phone", "email");
			});

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("A".repeat(121), 1899, "0".repeat(21), "a@b")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("fullName", "yearOfBirth", "phone", "email");
			});

		verify(userRepository, never()).saveAndFlush(any());
		verifyNoInteractions(historyService);
	}

	@Test
	void residentMayOnlyUpdateFullNameAndCannotModifyStaffProfileFields() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UserEntity resident = new UserEntity(userId, Role.RESIDENT, null, "zalo-1", null, "Cư dân Cũ");
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(resident));
		when(credentialService.findCredential(userId)).thenReturn(Optional.empty());

		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cư dân Mới", 1995, "0901234567", "a@b.vn")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("yearOfBirth", "phone", "email");
			});

		assertThatThrownBy(() -> useCase.updateMe(
			actor,
			new UpdateMeRequest("Cư dân Mới", null, null, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("yearOfBirth", "phone", "email");
			});

		MeResponse updated = useCase.updateMe(actor, UpdateMeRequest.withFullNameOnly("  Cư dân Mới  "));
		assertThat(updated.fullName()).isEqualTo("Cư dân Mới");
		verify(historyService).recordAccount(
			HistoryActor.user(userId),
			new HistoryEventPayload.AccountProfileUpdatedPayload(userId, List.of("fullName"))
		);
	}

	@Test
	void lockedUserAfterRowLockIsRejectedWithoutSaving() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID userId = UUID.randomUUID();
		UserEntity lockedUser = new UserEntity(userId, Role.WARD_OFFICER, null, null, "officer", "Cán bộ");
		lockedUser.lockAt(Instant.parse("2026-12-25T13:59:00Z"));
		when(userRepository.findByIdForUpdate(userId)).thenReturn(Optional.of(lockedUser));

		AuthenticatedActor actor = new AuthenticatedActor(userId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());
		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		assertThatThrownBy(() -> useCase.updateMe(actor, UpdateMeRequest.withFullNameOnly("Tên Mới")))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNAUTHENTICATED);

		verify(userRepository, never()).saveAndFlush(any());
		verifyNoInteractions(historyService);
	}
}
