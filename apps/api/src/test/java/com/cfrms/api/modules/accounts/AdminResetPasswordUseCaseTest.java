package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

class AdminResetPasswordUseCaseTest {

	private static final String REPLACEMENT_CREDENTIAL = "test-only-reset-fixture";
	private static final AuthenticatedActor ADMIN_ACTOR = new AuthenticatedActor(
		UUID.randomUUID(),
		Role.ADMIN,
		ClientType.WEB,
		UUID.randomUUID()
	);

	@Test
	void resetPasswordRunsOutsideTransactionValidatesAndRedactsToString() throws Exception {
		assertThat(AdminResetPasswordUseCase.class.isAnnotationPresent(Transactional.class)).isFalse();
		assertThat(
			AdminResetPasswordUseCase.class
				.getMethod("resetPassword", AuthenticatedActor.class, UUID.class, AdminResetPasswordRequest.class)
				.isAnnotationPresent(Transactional.class)
		).isFalse();

		AdminResetPasswordRequest request = new AdminResetPasswordRequest(REPLACEMENT_CREDENTIAL);
		assertThat(request.toString())
			.contains("[REDACTED]")
			.doesNotContain(REPLACEMENT_CREDENTIAL);

		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		AdminResetPasswordCommitUseCase commitUseCase = mock(AdminResetPasswordCommitUseCase.class);

		AdminResetPasswordUseCase useCase = new AdminResetPasswordUseCase(
			userRepository, credentialService, commitUseCase
		);

		UUID staffId = UUID.randomUUID();
		for (String invalid : new String[] { null, "        ", "short", "a\u0000bbbbbb", "p".repeat(257) }) {
			assertThatThrownBy(() -> useCase.resetPassword(
				ADMIN_ACTOR, staffId, new AdminResetPasswordRequest(invalid)
			))
				.isInstanceOf(BusinessException.class)
				.satisfies(ex -> {
					BusinessException be = (BusinessException) ex;
					assertThat(be.getCode()).isEqualTo(ApiErrorCode.VALIDATION_FAILED);
					assertThat(be.getFields()).extracting("field").containsExactly("newPassword");
				});
		}

		verifyNoInteractions(userRepository, credentialService, commitUseCase);

		UUID missingId = UUID.randomUUID();
		UUID residentId = UUID.randomUUID();
		when(userRepository.findById(missingId)).thenReturn(Optional.empty());
		when(userRepository.findById(residentId))
			.thenReturn(Optional.of(new UserEntity(residentId, Role.RESIDENT, null, "zalo-1")));

		assertThatThrownBy(() -> useCase.resetPassword(ADMIN_ACTOR, missingId, request))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		assertThatThrownBy(() -> useCase.resetPassword(ADMIN_ACTOR, residentId, request))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.NOT_FOUND);

		verifyNoInteractions(credentialService, commitUseCase);
	}

	@Test
	void encodesPasswordBeforeDelegatingToCommitUseCase() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		AdminResetPasswordCommitUseCase commitUseCase = mock(AdminResetPasswordCommitUseCase.class);

		UUID staffId = UUID.randomUUID();
		UserEntity staff = new UserEntity(staffId, Role.WARD_OFFICER, null, null, "cb.phuong", "Cán bộ");
		AdminUserResponse expected = new AdminUserResponse(
			staffId, "cb.phuong", "Cán bộ", Role.WARD_OFFICER,
			null, null, null, null, null, null, null, null, false, null, true
		);
		when(userRepository.findById(staffId)).thenReturn(Optional.of(staff));
		when(credentialService.encodePassword(REPLACEMENT_CREDENTIAL)).thenReturn("$argon2id$reset-hash");
		when(commitUseCase.commitResetPassword(ADMIN_ACTOR, staffId, "$argon2id$reset-hash")).thenReturn(expected);

		AdminResetPasswordUseCase useCase = new AdminResetPasswordUseCase(
			userRepository, credentialService, commitUseCase
		);

		AdminUserResponse actual = useCase.resetPassword(
			ADMIN_ACTOR, staffId, new AdminResetPasswordRequest(REPLACEMENT_CREDENTIAL)
		);
		assertThat(actual).isEqualTo(expected);

		InOrder order = inOrder(credentialService, commitUseCase);
		order.verify(credentialService).encodePassword(REPLACEMENT_CREDENTIAL);
		order.verify(commitUseCase).commitResetPassword(ADMIN_ACTOR, staffId, "$argon2id$reset-hash");
	}

	@Test
	void rejectsSelfResetPasswordWithoutTouchingDatabaseOrEncoder() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		AdminResetPasswordCommitUseCase commitUseCase = mock(AdminResetPasswordCommitUseCase.class);

		AdminResetPasswordUseCase useCase = new AdminResetPasswordUseCase(
			userRepository, credentialService, commitUseCase
		);

		assertThatThrownBy(() -> useCase.resetPassword(
			ADMIN_ACTOR, ADMIN_ACTOR.userId(), new AdminResetPasswordRequest(REPLACEMENT_CREDENTIAL)
		))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.CONFLICT);

		verifyNoInteractions(userRepository, credentialService, commitUseCase);
	}
}
