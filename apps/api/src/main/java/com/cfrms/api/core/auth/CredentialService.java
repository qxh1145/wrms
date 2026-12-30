package com.cfrms.api.core.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sole writer for {@code credential} rows (AD-25 rule 2, AD-27 rule 1, NFR-5).
 * Never logs raw passwords or Argon2 hashes and never exposes them in API responses.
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
	 * Batch-reads {@code mustChangePassword} flags for a collection of users in one query.
	 */
	public Map<UUID, Boolean> findMustChangePasswordFlags(Collection<UUID> userIds) {
		Objects.requireNonNull(userIds, "userIds");
		if (userIds.isEmpty()) {
			return Map.of();
		}
		Map<UUID, Boolean> flags = new HashMap<>();
		for (CredentialEntity entity : credentialRepository.findAllByUserIdIn(userIds)) {
			flags.put(entity.getUserId(), entity.isMustChangePassword());
		}
		return Map.copyOf(flags);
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
	 * Performs a constant-cost dummy Argon2 check when the username does not exist or when the
	 * credential is in temporary lockout so latency stays comparable.
	 */
	public void verifyDummyPassword(String rawPassword) {
		passwordEncoder.matches(rawPassword == null ? "" : rawPassword, dummyPasswordHash);
	}

	/**
	 * Encodes {@code rawPassword} with Argon2id outside a database transaction.
	 */
	public String encodePassword(String rawPassword) {
		if (rawPassword == null || rawPassword.isBlank()) {
			throw new IllegalArgumentException("rawPassword must not be null or blank");
		}
		return passwordEncoder.encode(rawPassword);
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
		createPasswordCredentialWithHash(userId, encodePassword(rawPassword), mustChangePassword);
	}

	/**
	 * Persists a password credential from an already-encoded Argon2id hash so callers can perform
	 * expensive password hashing outside the database transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void createPasswordCredentialWithHash(
		UUID userId,
		String encodedPasswordHash,
		boolean mustChangePassword
	) {
		Objects.requireNonNull(userId, "userId");
		if (encodedPasswordHash == null || encodedPasswordHash.isBlank()) {
			throw new IllegalArgumentException("encodedPasswordHash must not be null or blank");
		}
		if (credentialRepository.existsById(userId)) {
			throw new IllegalStateException("Credential already exists for user " + userId);
		}
		Instant now = Instant.now(clock);
		CredentialEntity entity = new CredentialEntity(
			userId,
			encodedPasswordHash,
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
	 * Persists a pre-encoded Argon2id {@code preEncodedHash}, clears {@code must_change_password},
	 * and resets failed-attempt counters inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void updatePasswordHashAndClearMustChange(UUID userId, String preEncodedHash) {
		Objects.requireNonNull(userId, "userId");
		if (preEncodedHash == null || preEncodedHash.isBlank()) {
			throw new IllegalArgumentException("preEncodedHash must not be null or blank");
		}
		int updated = credentialRepository.updatePasswordAndClearMustChange(
			userId,
			preEncodedHash,
			Instant.now(clock)
		);
		if (updated != 1) {
			throw new IllegalStateException("Expected credential row for user " + userId + ", updated=" + updated);
		}
	}

	/**
	 * Persists a pre-encoded Argon2id {@code preEncodedHash}, sets {@code must_change_password = TRUE},
	 * and resets failed-attempt counters and temporary login lockout inside the caller's active transaction.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void resetPasswordHashAndRequireChange(UUID userId, String preEncodedHash) {
		Objects.requireNonNull(userId, "userId");
		if (preEncodedHash == null || preEncodedHash.isBlank()) {
			throw new IllegalArgumentException("preEncodedHash must not be null or blank");
		}
		int updated = credentialRepository.resetPasswordAndRequireChange(
			userId,
			preEncodedHash,
			Instant.now(clock)
		);
		if (updated != 1) {
			throw new IllegalStateException("Expected credential row for user " + userId + ", updated=" + updated);
		}
	}
}
