package com.cfrms.api.modules.assignee;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * FCM device token registration payload for {@code POST /api/v1/assignee/device-token} (Story 1.6).
 */
@Schema(name = "DeviceTokenRequest", description = "Register or reassign an FCM device token")
public record DeviceTokenRequest(
		@NotBlank(message = "Vui lòng gửi token thiết bị.")
		@Size(max = 512, message = "Token thiết bị tối đa 512 ký tự.")
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Native FCM registration token")
		String token) {
}
