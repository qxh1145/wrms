package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Transactional second half of the web login (Story 1.3). Locks the credential row
 * ({@code SELECT ... FOR UPDATE}) so concurrent attempts for one account are serialized, then
 * decides lockout, records the failed attempt with one atomic {@code UPDATE}, or creates the
 * session. Never throws for expected rejections so the counter update commits.
 */
@Service
public class WebLoginCommitUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;
	private final Clock clock;

	WebLoginCommitUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		SessionService sessionService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService,
		Clock clock
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
		this.clock = clock;
	}

	@Transactional
	public WebLoginUseCase.Outcome complete(
		UUID userId,
		String verifiedPasswordHash,
		boolean passwordMatches,
		ClientType requestedClient
	) {
		Optional<CredentialSnapshot> maybeCredential = credentialService.findCredentialForUpdate(userId);
		if (maybeCredential.isEmpty()) {
			return new WebLoginUseCase.Outcome.InvalidCredentials();
		}
		CredentialSnapshot credential = maybeCredential.get();

		// Authoritative lockout check under the row lock: attempts that raced past the unlocked
		// pre-check observe the lock set by the fifth failure and never increment further.
		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			return new WebLoginUseCase.Outcome.LoginLocked();
		}

		if (!credential.passwordHash().equals(verifiedPasswordHash)) {
			return new WebLoginUseCase.Outcome.InvalidCredentials();
		}

		if (!passwordMatches) {
			credentialService.recordFailedAttemptAtomic(
				userId,
				WebLoginUseCase.MAX_FAILED_ATTEMPTS,
				WebLoginUseCase.LOCKOUT_DURATION
			);
			return new WebLoginUseCase.Outcome.InvalidCredentials();
		}

		Optional<UserEntity> maybeUser = userRepository.findById(userId);
		if (maybeUser.isEmpty()) {
			return new WebLoginUseCase.Outcome.InvalidCredentials();
		}
		UserEntity user = maybeUser.get();

		if (user.getLockedAt() != null) {
			return new WebLoginUseCase.Outcome.AccountLocked();
		}
		if (user.getRole().expectedClientType() != requestedClient) {
			return new WebLoginUseCase.Outcome.WrongPlatform(user.getRole().expectedClientType());
		}

		credentialService.resetFailedAttempts(userId);
		CreatedSession session = sessionService.createSession(user.getId(), user.getRole(), requestedClient);
		MeResponse me = AdminUserSupport.toMeResponse(
			user,
			credential.mustChangePassword(),
			unitLookupReader,
			storageService
		);
		return new WebLoginUseCase.Outcome.Authenticated(session, me);
	}
}
