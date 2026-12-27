package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.cfrms.api.core.auth.Role;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Currently authenticated account profile returned by {@code GET /api/v1/me},
 * {@code PATCH /api/v1/me}, {@code POST/DELETE /api/v1/me/avatar},
 * {@code POST /api/v1/auth/login}, and {@code POST /api/v1/auth/zalo} (Story 1.3, Story 1.7, Story 1.8).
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
		boolean mustChangePassword,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		UUID unitId,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String unitCode,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String unitName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String position,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		Integer yearOfBirth,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true, description = "Date of birth (YYYY-MM-DD)")
		LocalDate dateOfBirth,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String phone,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String email,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		String avatarUrl,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
		Instant registeredAt) {
}
