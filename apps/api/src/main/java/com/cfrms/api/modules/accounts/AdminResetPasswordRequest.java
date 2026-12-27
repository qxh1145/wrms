package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for resetting a staff account password via
 * {@code POST /api/v1/admin/users/{id}/reset-password} (Story 1.5).
 */
@Schema(name = "AdminResetPasswordRequest", description = "Payload for resetting a staff account password")
public record AdminResetPasswordRequest(
	@Schema(
		requiredMode = Schema.RequiredMode.REQUIRED,
		minLength = 8,
		maxLength = 256,
		description = "New password (minimum 8 characters); user must change it on next login"
	)
	String newPassword
) {

	@Override
	public String toString() {
		return "AdminResetPasswordRequest[newPassword=[REDACTED]]";
	}
}
