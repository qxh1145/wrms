package com.cfrms.api.core.auth;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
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

	CredentialService(
		CredentialRepository credentialRepository,
		PasswordEncoder passwordEncoder,
		Clock clock
	) {
		this.credentialRepository = credentialRepository;
		this.passwordEncoder = passwordEncoder;
		this.clock = clock;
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
}
