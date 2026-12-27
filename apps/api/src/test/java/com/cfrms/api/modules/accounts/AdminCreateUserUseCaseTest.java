package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

class AdminCreateUserUseCaseTest {

	private static final String INITIAL_CREDENTIAL = "test-only-initial-fixture";
	private static final AuthenticatedActor ADMIN_ACTOR = new AuthenticatedActor(
		UUID.randomUUID(),
		Role.ADMIN,
		ClientType.WEB,
		UUID.randomUUID()
	);

	@Test
	void createUserRunsOutsideTransactionAndSkipsArgon2OnValidationOrDuplicatePrecheck() throws Exception {
		assertThat(AdminCreateUserUseCase.class.isAnnotationPresent(Transactional.class)).isFalse();
		assertThat(
			AdminCreateUserUseCase.class.getMethod("createUser", AuthenticatedActor.class, AdminCreateUserRequest.class)
				.isAnnotationPresent(Transactional.class)
		).isFalse();

		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		AdminCreateUserCommitUseCase commitUseCase = mock(AdminCreateUserCommitUseCase.class);

		AdminCreateUserUseCase useCase = new AdminCreateUserUseCase(
			userRepository, credentialService, unitLookupReader, commitUseCase
		);

		// RESIDENT role rejected without hashing.
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("resident1", "Người dân", Role.RESIDENT, null, null, INITIAL_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.VALIDATION_FAILED);

		// Multiple invalid fields return all field errors in one response (no bean-validation short circuit).
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("ab", "\u00A0\u200B", Role.RESIDENT, null, "P".repeat(121), "123")
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("username", "fullName", "position", "role", "initialPassword");
			});

		// NUL byte, format chars, boundary lengths, and pattern failures fail cleanly.
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest(
				"bad@user",
				"Nguyễn\u0000Văn A",
				Role.WARD_OFFICER,
				null,
				"Chuyên\u0000viên",
				"        "
			)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("username", "fullName", "position", "initialPassword");
			});

		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest(
				"a".repeat(51),
				"H".repeat(121),
				Role.WARD_OFFICER,
				null,
				null,
				"p".repeat(257)
			)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getFields()).extracting("field")
					.containsExactlyInAnyOrder("username", "fullName", "initialPassword");
			});

		verifyNoInteractions(credentialService, commitUseCase);

		when(userRepository.existsByUsernameIgnoreCase("existing.staff")).thenReturn(true);
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("existing.staff", "Cán bộ cũ", Role.WARD_OFFICER, null, null, INITIAL_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.ALREADY_EXISTS);
				assertThat(be.getFields()).extracting("field").containsExactly("username");
			});

		verify(credentialService, never()).encodePassword(anyString());
		verifyNoInteractions(commitUseCase);
	}

	@Test
	void encodePasswordRunsBeforeCommitAndTranslatesConstraintRacesAndRedactsToString() {
		AdminCreateUserRequest requestWithPadding = new AdminCreateUserRequest(
			"  " + "a".repeat(50) + "  ",
			"  " + "B".repeat(120) + "  ",
			Role.WARD_OFFICER,
			null,
			"   ",
			INITIAL_CREDENTIAL
		);
		assertThat(requestWithPadding.toString())
			.contains("[REDACTED]")
			.doesNotContain(INITIAL_CREDENTIAL);

		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		AdminCreateUserCommitUseCase commitUseCase = mock(AdminCreateUserCommitUseCase.class);

		UUID unitId = UUID.randomUUID();
		when(unitLookupReader.findById(unitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(unitId, "KTHTDT", "Phòng KTHTDT", true, false)));
		when(userRepository.existsByUsernameIgnoreCase("assignee.1")).thenReturn(false);
		when(userRepository.existsByUsernameIgnoreCase("a".repeat(50))).thenReturn(false);
		when(credentialService.encodePassword(INITIAL_CREDENTIAL)).thenReturn("$argon2id$encoded");

		AdminCreateUserUseCase useCase = new AdminCreateUserUseCase(
			userRepository, credentialService, unitLookupReader, commitUseCase
		);

		// Padded strings whose trimmed length equals max are accepted and trimmed; blank position becomes null.
		useCase.createUser(ADMIN_ACTOR, requestWithPadding);
		verify(commitUseCase).commitCreate(
			ADMIN_ACTOR.userId(), "a".repeat(50), "B".repeat(120), Role.WARD_OFFICER, null, null, "$argon2id$encoded"
		);

		AdminUserResponse expected = new AdminUserResponse(
			UUID.randomUUID(), "assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE,
			unitId, "KTHTDT", "Phòng KTHTDT", "Chuyên viên", null, null, null, null, null, false, null, true
		);
		when(commitUseCase.commitCreate(
			ADMIN_ACTOR.userId(), "assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, "Chuyên viên", "$argon2id$encoded"
		)).thenReturn(expected);

		AdminUserResponse actual = useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest(" assignee.1 ", " Cán bộ A ", Role.TASK_ASSIGNEE, unitId, " Chuyên viên ", INITIAL_CREDENTIAL)
		);
		assertThat(actual).isEqualTo(expected);

		InOrder order = inOrder(credentialService, commitUseCase);
		order.verify(credentialService).encodePassword(INITIAL_CREDENTIAL);
		order.verify(commitUseCase).commitCreate(
			ADMIN_ACTOR.userId(), "assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, "Chuyên viên", "$argon2id$encoded"
		);

		ConstraintViolationException uniqueViolation = new ConstraintViolationException(
			"duplicate key",
			new SQLException("duplicate key"),
			"uq_user_username_lower"
		);
		doThrow(new DataIntegrityViolationException("unique violation", uniqueViolation))
			.when(commitUseCase)
			.commitCreate(any(), any(), any(), any(), any(), any(), any());

		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, null, INITIAL_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.ALREADY_EXISTS);
				assertThat(be.getFields()).extracting("field").containsExactly("username");
			});

		// Message-only fallback without ConstraintViolationException.
		doThrow(new DataIntegrityViolationException("violates uq_user_username_lower constraint"))
			.when(commitUseCase)
			.commitCreate(any(), any(), any(), any(), any(), any(), any());
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, null, INITIAL_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.ALREADY_EXISTS);

		// Concurrent unit deletion translates FK violation to 400 VALIDATION_FAILED.
		ConstraintViolationException fkViolation = new ConstraintViolationException(
			"fk violation",
			new SQLException("fk violation"),
			"user_unit_id_fkey"
		);
		doThrow(new DataIntegrityViolationException("fk violation", fkViolation))
			.when(commitUseCase)
			.commitCreate(any(), any(), any(), any(), any(), any(), any());

		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, null, INITIAL_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field").containsExactly("unitId");
			});

		// Unrelated DataIntegrityViolationException is rethrown.
		doThrow(new DataIntegrityViolationException("other db constraint"))
			.when(commitUseCase)
			.commitCreate(any(), any(), any(), any(), any(), any(), any());
		assertThatThrownBy(() -> useCase.createUser(
			ADMIN_ACTOR,
			new AdminCreateUserRequest("assignee.1", "Cán bộ A", Role.TASK_ASSIGNEE, unitId, null, INITIAL_CREDENTIAL)
		)).isInstanceOf(DataIntegrityViolationException.class);
	}
}
