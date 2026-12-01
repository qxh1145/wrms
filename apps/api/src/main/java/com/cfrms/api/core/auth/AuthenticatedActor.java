package com.cfrms.api.core.auth;

import java.util.UUID;

/**
 * Authenticated principal attached to the Spring Security context by
 * {@link SessionAuthenticationFilter}.
 */
public record AuthenticatedActor(
		UUID userId,
		Role role,
		ClientType clientType,
		UUID sessionId) {
}
