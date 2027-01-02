package com.cfrms.api.modules.accounts;

import java.util.UUID;

import com.cfrms.api.core.auth.Role;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for creating a staff user via {@code POST /api/v1/admin/users} (Story 1.4).
 */
@Schema(name = "AdminCreateUserRequest", description = "Payload for creating a staff account")
public record AdminCreateUserRequest(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 3, maxLength = 50, description = "Unique staff username (3-50 chars: letters, digits, ., _, -)")
		String username,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 1, maxLength = 120, description = "Staff display full name")
		String fullName,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, enumAsRef = true, description = "Staff role (RESIDENT is rejected)")
		Role role,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)")
		UUID unitId,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 120, description = "Optional staff job title / position")
		String position,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 8, maxLength = 256, description = "Initial password (minimum 8 characters); user must change it on first login")
		String initialPassword) {

	@Override
	public String toString() {
		return "AdminCreateUserRequest[username=" + username
			+ ", fullName=" + fullName
			+ ", role=" + role
			+ ", unitId=" + unitId
			+ ", position=" + position
			+ ", initialPassword=[REDACTED]]";
	}
}
