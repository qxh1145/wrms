package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Password change payload used by forced first-login password change (Story 1.3) and
 * voluntary self-service password change (Story 1.7).
 */
@Schema(name = "ChangePasswordRequest", description = "Password change request payload")
public record ChangePasswordRequest(
		@NotBlank(message = "Vui lòng nhập mật khẩu hiện tại.")
		@Size(max = 256, message = "Mật khẩu tối đa 256 ký tự.")
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Current password")
		String currentPassword,
		@NotBlank(message = "Vui lòng nhập mật khẩu mới.")
		@Size(max = 256, message = "Mật khẩu tối đa 256 ký tự.")
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "New password (at least 8 characters, distinct from current)")
		String newPassword) {

	@Override
	public String toString() {
		return "ChangePasswordRequest[currentPassword=[REDACTED], newPassword=[REDACTED]]";
	}
}
