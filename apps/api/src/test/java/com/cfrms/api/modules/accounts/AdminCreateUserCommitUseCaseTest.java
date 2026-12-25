package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryService;

class AdminCreateUserCommitUseCaseTest {

	@Test
	void commitCreateChecksDuplicateInTransactionAndUsesShareLockForUnitValidation() throws Exception {
		assertThat(
			AdminCreateUserCommitUseCase.class
				.getMethod("commitCreate", UUID.class, String.class, String.class, Role.class, UUID.class, String.class, String.class)
				.isAnnotationPresent(Transactional.class)
		).isTrue();

		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		HistoryService historyService = mock(HistoryService.class);

		AdminCreateUserCommitUseCase commitUseCase = new AdminCreateUserCommitUseCase(
			userRepository, credentialService, unitLookupReader, historyService
		);

		UUID actorId = UUID.randomUUID();
		when(userRepository.existsByUsernameIgnoreCase("dup.user")).thenReturn(true);
		assertThatThrownBy(() -> commitUseCase.commitCreate(
			actorId, "dup.user", "Dup User", Role.WARD_OFFICER, null, null, "$argon2id$hash"
		))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.ALREADY_EXISTS);

		verifyNoInteractions(credentialService, historyService);

		UUID unitId = UUID.randomUUID();
		when(userRepository.existsByUsernameIgnoreCase("assignee.hidden")).thenReturn(false);
		when(unitLookupReader.findByIdForShare(unitId))
			.thenReturn(Optional.of(new StaffUnitLookupReader.UnitInfo(unitId, "KTHTDT", "Phòng KTHTDT", true, true)));

		assertThatThrownBy(() -> commitUseCase.commitCreate(
			actorId, "assignee.hidden", "Hidden Unit", Role.TASK_ASSIGNEE, unitId, "Chuyên viên", "$argon2id$hash"
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException be = (BusinessException) ex;
				assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
				assertThat(be.getFields()).extracting("field").containsExactly("unitId");
			});

		verify(unitLookupReader).findByIdForShare(unitId);
		verifyNoInteractions(credentialService, historyService);
	}
}
