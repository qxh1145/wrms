package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.SessionService;

/**
 * Authenticates web accounts using username and Argon2id password credential (Story 1.3,
 * NFR-5, AD-5). Returns a sealed {@link Outcome} instead of throwing inside
 * {@code @Transactional} so atomic failed-attempt increments commit before returning 401.
 */
@Service
public class WebLoginUseCase {

	static final int MAX_FAILED_ATTEMPTS = 5;
	static final Duration LOCKOUT_DURATION = Duration.ofMinutes(15);

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final Clock clock;

	WebLoginUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		SessionService sessionService,
		Clock clock
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.clock = clock;
	}

	@Transactional
	public Outcome authenticate(LoginRequest request) {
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
			return new Outcome.LoginLocked();
		}

		if (!credentialService.matchesPassword(request.password(), credential.passwordHash())) {
			credentialService.recordFailedAttemptAtomic(user.getId(), MAX_FAILED_ATTEMPTS, LOCKOUT_DURATION);
			return new Outcome.InvalidCredentials();
		}

		if (user.getLockedAt() != null) {
			return new Outcome.AccountLocked();
		}

		if (user.getRole().expectedClientType() != ClientType.WEB) {
			return new Outcome.WrongPlatform(user.getRole().expectedClientType());
		}

		credentialService.resetFailedAttempts(user.getId());
		CreatedSession session = sessionService.createSession(user.getId(), user.getRole(), ClientType.WEB);
		MeResponse me = new MeResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			credential.mustChangePassword()
		);
		return new Outcome.Authenticated(session, me);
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
