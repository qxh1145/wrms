package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.UUID;

/**
 * Result of creating a server-side session; {@code rawToken} is returned once to the caller
 * and never persisted.
 */
public record CreatedSession(
		UUID sessionId,
		String rawToken,
		ClientType clientType,
		Instant expiresAt) {
}
