package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;

/**
 * Authenticates web accounts using username and Argon2id password credential (Story 1.3,
 * NFR-5, AD-5).
 * <p>
 * The expensive Argon2id verification runs here <strong>outside</strong> any database
 * transaction so no connection is held while hashing. The authoritative lockout decision,
 * the atomic failed-attempt update, and session creation then run in
 * {@link WebLoginCommitUseCase} under a row lock. That step returns a sealed {@link Outcome}
 * instead of throwing, so the failed-attempt increment commits before the controller answers
 * 401.
 */
@Service
public class WebLoginUseCase {

	static final int MAX_FAILED_ATTEMPTS = 5;
	static final Duration LOCKOUT_DURATION = Duration.ofMinutes(15);

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final WebLoginCommitUseCase commitUseCase;
	private final Clock clock;

	WebLoginUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		WebLoginCommitUseCase commitUseCase,
		Clock clock
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.commitUseCase = commitUseCase;
		this.clock = clock;
	}

	public Outcome authenticate(LoginRequest request, ClientType requestedClient) {
		String trimmedUsername = request.username().trim();
		Optional<UserEntity> maybeUser = userRepository.findByUsernameIgnoreCase(trimmedUsername);
		if (maybeUser.isEmpty()) {
			credentialService.verifyDummyPassword(request.password());
			return new Outcome.InvalidCredentials();
		}

		UserEntity user = maybeUser.get();
		Optional<CredentialSnapshot> maybeCredential = credentialService.findCredential(user.getId());
		if (maybeCredential.isEmpty()) {
			credentialService.verifyDummyPassword(request.password());
			return new Outcome.InvalidCredentials();
		}

		CredentialSnapshot credential = maybeCredential.get();
		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			// Spend the same Argon2id time as a normal attempt so the locked branch is not
			// distinguishable by latency.
			credentialService.verifyDummyPassword(request.password());
			return new Outcome.LoginLocked();
		}

		boolean passwordMatches = credentialService.matchesPassword(request.password(), credential.passwordHash());
		return commitUseCase.complete(user.getId(), credential.passwordHash(), passwordMatches, requestedClient);
	}

	sealed interface Outcome {

		record Authenticated(CreatedSession session, MeResponse me) implements Outcome {
		}

		record InvalidCredentials() implements Outcome {
		}

		record LoginLocked() implements Outcome {
		}

		record AccountLocked() implements Outcome {
		}

		record WrongPlatform(ClientType expectedClient) implements Outcome {
		}
	}
}
