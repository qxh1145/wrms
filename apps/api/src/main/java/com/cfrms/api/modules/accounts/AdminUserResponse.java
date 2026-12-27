package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.cfrms.api.core.auth.Role;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Staff account summary returned by {@code /api/v1/admin/users} endpoints (Story 1.4, Story 1.7).
 * Never exposes password hashes or resident external identities.
 */
@Schema(name = "AdminUserResponse", description = "Staff account details")
public record AdminUserResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String username,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String fullName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true) Role role,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) UUID unitId,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String unitCode,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String unitName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String position,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Integer yearOfBirth,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true, description = "Date of birth (YYYY-MM-DD)") LocalDate dateOfBirth,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String phone,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String email,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String avatarUrl,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean locked,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Instant lockedAt,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean mustChangePassword) {
}
