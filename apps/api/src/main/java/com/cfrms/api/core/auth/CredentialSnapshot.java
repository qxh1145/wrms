package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable read-only projection of a staff password credential exposed by
 * {@link CredentialService} to feature modules without leaking JPA entities (AD-27 rule 1).
 */
public record CredentialSnapshot(
		UUID userId,
		String passwordHash,
		boolean mustChangePassword,
		int failedAttempts,
		Instant lockedUntil) {
}
