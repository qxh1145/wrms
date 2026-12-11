package com.cfrms.api.modules.accounts;

import java.util.UUID;

import com.cfrms.api.core.auth.Role;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Currently authenticated account profile returned by {@code GET /api/v1/me} and
 * {@code POST /api/v1/auth/login} (Story 1.3).
 */
@Schema(name = "MeResponse", description = "Authenticated account summary")
public record MeResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
		UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String username,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String fullName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true)
		Role role,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
		boolean mustChangePassword) {
}
