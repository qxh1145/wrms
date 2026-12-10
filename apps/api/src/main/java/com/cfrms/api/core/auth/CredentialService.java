package com.cfrms.api.core.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sole writer for {@code credential} rows (AD-25 rule 2, AD-27 rule 1, NFR-5).
 * Never exposes or logs raw passwords or Argon2 hashes.
 */
@Service
public class CredentialService {

	private final CredentialRepository credentialRepository;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;
	private final String dummyPasswordHash;

	CredentialService(
		CredentialRepository credentialRepository,
		PasswordEncoder passwordEncoder,
		Clock clock
	) {
		this.credentialRepository = credentialRepository;
		this.passwordEncoder = passwordEncoder;
		this.clock = clock;
		this.dummyPasswordHash = passwordEncoder.encode("cfrms-dummy-timing-equalization");
	}

	public Optional<CredentialSnapshot> findCredential(UUID userId) {
		Objects.requireNonNull(userId, "userId");
		return credentialRepository.findById(userId).map(CredentialService::toSnapshot);
	}

	/**
	 * Reads the credential with a row lock ({@code SELECT ... FOR UPDATE}) inside the caller's
	 * transaction so concurrent attempts for one account are serialized.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public Optional<CredentialSnapshot> findCredentialForUpdate(UUID userId) {
		Objects.requireNonNull(userId, "userId");
		return credentialRepository.findByUserIdForUpdate(userId).map(CredentialService::toSnapshot);
	}

	private static CredentialSnapshot toSnapshot(CredentialEntity entity) {
		return new CredentialSnapshot(
			entity.getUserId(),
			entity.getPasswordHash(),
			entity.isMustChangePassword(),
			entity.getFailedAttempts(),
			entity.getLockedUntil()
		);
	}

	public boolean matchesPassword(String rawPassword, String passwordHash) {
		if (rawPassword == null || passwordHash == null) {
			return false;
		}
		return passwordEncoder.matches(rawPassword, passwordHash);
	}

	/**
	 * Performs a constant-cost dummy Argon2 check when the username does not exist so valid
	 * and invalid usernames exhibit comparable login latency.
	 */
	public void verifyDummyPassword(String rawPassword) {
		passwordEncoder.matches(rawPassword == null ? "" : rawPassword, dummyPasswordHash);
	}

	/**
	 * Hashes {@code rawPassword} with Argon2id and stores the user's credential inside the
	 * caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void createPasswordCredential(UUID userId, String rawPassword, boolean mustChangePassword) {
		Objects.requireNonNull(userId, "userId");
		if (rawPassword == null || rawPassword.isBlank()) {
			throw new IllegalArgumentException("rawPassword must not be null or blank");
		}
		if (credentialRepository.existsById(userId)) {
			throw new IllegalStateException("Credential already exists for user " + userId);
		}
		String passwordHash = passwordEncoder.encode(rawPassword);
		Instant now = Instant.now(clock);
		CredentialEntity entity = new CredentialEntity(
			userId,
			passwordHash,
			mustChangePassword,
			0,
			null,
			now,
			now
		);
		credentialRepository.save(entity);
	}

	/**
	 * Atomically increments failed login attempts in SQL and sets {@code locked_until} when
	 * {@code maxAttempts} is reached inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void recordFailedAttemptAtomic(UUID userId, int maxAttempts, Duration lockDuration) {
		Objects.requireNonNull(userId, "userId");
		Objects.requireNonNull(lockDuration, "lockDuration");
		if (maxAttempts <= 0) {
			throw new IllegalArgumentException("maxAttempts must be positive");
		}
		Instant now = Instant.now(clock);
		Instant lockedUntil = now.plus(lockDuration);
		int updated = credentialRepository.recordFailedAttemptAtomic(userId, now, maxAttempts, lockedUntil);
		if (updated != 1) {
			throw new IllegalStateException("Expected credential row for user " + userId + ", updated=" + updated);
		}
	}

	/**
	 * Resets {@code failed_attempts} and clears {@code locked_until} on successful login.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void resetFailedAttempts(UUID userId) {
		Objects.requireNonNull(userId, "userId");
		int updated = credentialRepository.resetFailedAttempts(userId, Instant.now(clock));
		if (updated != 1) {
			throw new IllegalStateException("Expected credential row for user " + userId + ", updated=" + updated);
		}
	}

	/**
	 * Encodes {@code newRawPassword} with Argon2id, clears {@code must_change_password}, and
	 * resets failed-attempt counters inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void updatePasswordAndClearMustChange(UUID userId, String newRawPassword) {
		Objects.requireNonNull(userId, "userId");
		if (newRawPassword == null || newRawPassword.isBlank()) {
			throw new IllegalArgumentException("newRawPassword must not be null or blank");
		}
		String newHash = passwordEncoder.encode(newRawPassword);
		int updated = credentialRepository.updatePasswordAndClearMustChange(userId, newHash, Instant.now(clock));
		if (updated != 1) {
			throw new IllegalStateException("Expected credential row for user " + userId + ", updated=" + updated);
		}
	}
}
