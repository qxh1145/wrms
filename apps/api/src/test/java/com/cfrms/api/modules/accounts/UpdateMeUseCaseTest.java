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
import java.time.LocalDate;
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
	void dateOfBirthSyncsYearOfBirthValidatesBoundsMismatchAndResidentRejection() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);
		HistoryService historyService = mock(HistoryService.class);

		UUID staffId = UUID.randomUUID();
		UserEntity staff = new UserEntity(staffId, Role.WARD_OFFICER, null, null, "officer", "Cán bộ");
		when(userRepository.findByIdForUpdate(staffId)).thenReturn(Optional.of(staff));
		AuthenticatedActor staffActor = new AuthenticatedActor(staffId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());

		UpdateMeUseCase useCase = new UpdateMeUseCase(
			userRepository, credentialService, unitLookupReader, storageService, historyService, FIXED_CLOCK
		);

		UpdateMeRequest dobReq = UpdateMeRequest.withDateOfBirth("Cán bộ", LocalDate.of(1992, 8, 15), null, null);
		assertThat(dobReq.toString()).doesNotContain("1992").doesNotContain("08-15");

		MeResponse saved = useCase.updateMe(staffActor, dobReq);
		assertThat(saved.dateOfBirth()).isEqualTo(LocalDate.of(1992, 8, 15));
		assertThat(saved.yearOfBirth()).isEqualTo(1992);

		ArgumentCaptor<HistoryEventPayload> captor = ArgumentCaptor.forClass(HistoryEventPayload.class);
		verify(historyService).recordAccount(org.mockito.ArgumentMatchers.eq(HistoryActor.user(staffId)), captor.capture());
		assertThat(captor.getValue()).isEqualTo(
			new HistoryEventPayload.AccountProfileUpdatedPayload(staffId, List.of("dateOfBirth", "yearOfBirth"))
		);

		// Legacy yearOfBirth-only update with same year keeps dateOfBirth; different year clears dateOfBirth.
		MeResponse sameYear = useCase.updateMe(staffActor, new UpdateMeRequest("Cán bộ", 1992, null, null));
		assertThat(sameYear.dateOfBirth()).isEqualTo(LocalDate.of(1992, 8, 15));
		assertThat(sameYear.yearOfBirth()).isEqualTo(1992);

		MeResponse changedYear = useCase.updateMe(staffActor, new UpdateMeRequest("Cán bộ", 1993, null, null));
		assertThat(changedYear.dateOfBirth()).isNull();
		assertThat(changedYear.yearOfBirth()).isEqualTo(1993);

		// Re-set dateOfBirth then clear with null.
		useCase.updateMe(staffActor, UpdateMeRequest.withDateOfBirth("Cán bộ", LocalDate.of(1990, 1, 20), null, null));
		MeResponse cleared = useCase.updateMe(staffActor, UpdateMeRequest.withDateOfBirth("Cán bộ", null, null, null));
		assertThat(cleared.dateOfBirth()).isNull();
		assertThat(cleared.yearOfBirth()).isNull();

		// Invalid bounds and year/date mismatch fail validation.
		assertThatThrownBy(() -> useCase.updateMe(
			staffActor,
			UpdateMeRequest.withDateOfBirth("Cán bộ", LocalDate.of(2026, 12, 26), null, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("dateOfBirth"));

		assertThatThrownBy(() -> useCase.updateMe(
			staffActor,
			UpdateMeRequest.withDateOfBirth("Cán bộ", LocalDate.of(1899, 12, 31), null, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("dateOfBirth"));

		assertThatThrownBy(() -> useCase.updateMe(
			staffActor,
			new UpdateMeRequest("Cán bộ", LocalDate.of(1990, 5, 10), 1991, null, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("dateOfBirth"));

		// RESIDENT cannot send dateOfBirth (non-null or explicit null).
		UUID residentId = UUID.randomUUID();
		UserEntity resident = new UserEntity(residentId, Role.RESIDENT, null, "zalo-dob", null, "Cư dân");
		when(userRepository.findByIdForUpdate(residentId)).thenReturn(Optional.of(resident));
		AuthenticatedActor residentActor = new AuthenticatedActor(residentId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());

		assertThatThrownBy(() -> useCase.updateMe(
			residentActor,
			UpdateMeRequest.withDateOfBirth("Cư dân", LocalDate.of(1995, 3, 4), null, null)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactlyInAnyOrder("dateOfBirth", "phone", "email"));

		UpdateMeRequest dobOnlyNull = UpdateMeRequest.withFullNameOnly("Cư dân");
		dobOnlyNull.setDateOfBirth(null);
		assertThatThrownBy(() -> useCase.updateMe(residentActor, dobOnlyNull))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getFields()).extracting("field")
				.containsExactly("dateOfBirth"));
	}
}
