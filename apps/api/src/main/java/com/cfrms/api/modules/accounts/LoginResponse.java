package com.cfrms.api.modules.accounts;

import java.util.UUID;

import com.cfrms.api.core.auth.Role;
import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Login result for {@code POST /api/v1/auth/login}. Web sessions omit {@code token}
 * (cookie delivery); mobile sessions include the opaque Bearer token in the body (Story 1.6).
 */
@Schema(name = "LoginResponse", description = "Login result with optional Bearer token for mobile")
public record LoginResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
		UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String username,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String fullName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true)
		Role role,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
		boolean mustChangePassword,
		@JsonInclude(JsonInclude.Include.NON_NULL)
		@Schema(
			requiredMode = Schema.RequiredMode.NOT_REQUIRED,
			nullable = true,
			description = "Opaque Bearer session token for mobile; omitted for web cookie sessions"
		)
		String token) {

	static LoginResponse from(MeResponse me, String token) {
		return new LoginResponse(
			me.id(),
			me.username(),
			me.fullName(),
			me.role(),
			me.mustChangePassword(),
			token
		);
	}
}
