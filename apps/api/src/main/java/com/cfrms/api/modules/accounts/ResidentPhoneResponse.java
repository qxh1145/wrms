package com.cfrms.api.modules.accounts;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Result of first-time resident phone registration. {@code phone} is returned to the
 * owning resident only and must not appear in logs or {@code toString()}.
 */
@Schema(name = "ResidentPhoneResponse", description = "Resident registration phone snapshot")
public record ResidentPhoneResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String phone,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean phoneVerified,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant registeredAt) {

	@Override
	public String toString() {
		return "ResidentPhoneResponse[phone=[REDACTED], phoneVerified=" + phoneVerified
			+ ", registeredAt=" + registeredAt + "]";
	}
}
