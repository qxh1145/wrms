package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Optional mobile logout payload. When {@code deviceToken} is present, the server deletes
 * that {@code device_token} row only if it still belongs to the logout actor (Story 1.6).
 */
@Schema(name = "LogoutRequest", description = "Optional device token to unregister on logout")
public record LogoutRequest(
		@Size(max = 512, message = "Token thiết bị tối đa 512 ký tự.")
		@Schema(
			requiredMode = Schema.RequiredMode.NOT_REQUIRED,
			nullable = true,
			description = "FCM device token for this device; omit when unavailable"
		)
		String deviceToken) {
}
