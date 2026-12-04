package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.util.UUID;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;

/**
 * Response body for local-only {@code POST /api/v1/auth/dev-session}. {@code token} is
 * {@code null} when the session is delivered via Web cookie.
 */
public record DevSessionResponse(
		UUID userId,
		Role role,
		ClientType clientType,
		String token,
		Instant expiresAt) {
}
