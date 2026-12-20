package com.cfrms.api.modules.accounts;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Login result for {@code POST /api/v1/auth/login}. Web sessions omit {@code token}
 * (cookie delivery); mobile sessions include the opaque Bearer token in the body (Story 1.6).
 * Shape mirrors {@code ZaloLoginResponse}: session token plus the {@link MeResponse} profile.
 */
@Schema(name = "LoginResponse", description = "Login result with optional Bearer token for mobile")
public record LoginResponse(
		@JsonInclude(JsonInclude.Include.NON_NULL)
		@Schema(
			requiredMode = Schema.RequiredMode.NOT_REQUIRED,
			nullable = true,
			description = "Opaque Bearer session token for mobile; omitted for web cookie sessions"
		)
		String token,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
		MeResponse user) {
}
