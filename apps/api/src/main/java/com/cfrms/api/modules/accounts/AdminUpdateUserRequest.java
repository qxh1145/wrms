package com.cfrms.api.modules.accounts;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for updating editable fields of a staff account via
 * {@code PATCH /api/v1/admin/users/{id}} (Story 1.4).
 * <p>
 * Username and role are intentionally omitted; Jackson rejects unknown properties with 400.
 */
@Schema(name = "AdminUpdateUserRequest", description = "Payload for editing a staff account's full name and processing unit")
public record AdminUpdateUserRequest(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 1, maxLength = 120, description = "Updated staff display full name")
		String fullName,
		@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Updated processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)")
		UUID unitId) {
}
