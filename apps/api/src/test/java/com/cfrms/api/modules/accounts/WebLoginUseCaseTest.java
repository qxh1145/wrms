package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.storage.StorageService;

class WebLoginUseCaseTest {

	private static final Instant FIXED_NOW = Instant.parse("2026-12-10T12:00:00Z");
	private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

	@Test
	void authenticateRunsOutsideTransactionAndEqualizesTimingOnLockedBranch() throws Exception {
		assertThat(WebLoginUseCase.class.isAnnotationPresent(Transactional.class)).isFalse();
		assertThat(
			WebLoginUseCase.class.getMethod("authenticate", LoginRequest.class, ClientType.class)
				.isAnnotationPresent(Transactional.class)
		).isFalse();

		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		WebLoginCommitUseCase commitUseCase = mock(WebLoginCommitUseCase.class);

		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity(userId, Role.WARD_OFFICER, null, null, "locked.officer", "Cán bộ Khóa");
		CredentialSnapshot lockedSnapshot = new CredentialSnapshot(
			userId, "$argon2id$dummy", false, 5, FIXED_NOW.plusSeconds(600)
		);
		when(userRepository.findByUsernameIgnoreCase("locked.officer")).thenReturn(Optional.of(user));
		when(credentialService.findCredential(userId)).thenReturn(Optional.of(lockedSnapshot));

		WebLoginUseCase useCase = new WebLoginUseCase(
			userRepository, credentialService, commitUseCase, FIXED_CLOCK
		);

		WebLoginUseCase.Outcome outcome = useCase.authenticate(
			new LoginRequest("locked.officer", "test-only-wrong-fixture"),
			ClientType.WEB
		);

		assertThat(outcome).isInstanceOf(WebLoginUseCase.Outcome.LoginLocked.class);
		verify(credentialService).verifyDummyPassword("test-only-wrong-fixture");
		verify(credentialService, never()).matchesPassword(any(), any());
		verify(commitUseCase, never()).complete(any(), any(), anyBoolean(), any());
	}

	@Test
	void commitRejectsStalePasswordHashRaceWithoutIssuingSessionOrRecordingFailure() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);
		StaffUnitLookupReader unitLookupReader = mock(StaffUnitLookupReader.class);
		StorageService storageService = mock(StorageService.class);

		UUID userId = UUID.randomUUID();
		CredentialSnapshot rotatedCredential = new CredentialSnapshot(
			userId, "$argon2id$new-hash", false, 0, null
		);
		when(credentialService.findCredentialForUpdate(userId)).thenReturn(Optional.of(rotatedCredential));

		WebLoginCommitUseCase commitUseCase = new WebLoginCommitUseCase(
			userRepository, credentialService, sessionService, unitLookupReader, storageService, FIXED_CLOCK
		);

		assertThat(commitUseCase.complete(userId, "$argon2id$old-hash", true, ClientType.WEB))
			.isInstanceOf(WebLoginUseCase.Outcome.InvalidCredentials.class);
		assertThat(commitUseCase.complete(userId, "$argon2id$old-hash", false, ClientType.WEB))
			.isInstanceOf(WebLoginUseCase.Outcome.InvalidCredentials.class);

		verify(credentialService, never()).recordFailedAttemptAtomic(any(), anyInt(), any());
		verify(sessionService, never()).createSession(any(), any(), any());
	}
}
