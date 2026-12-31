package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body of {@code POST /api/v1/resident/phone} (Story 1.9). Shape is validated in the use case
 * against the active deployment source so ZALO can reject a raw {@code phone} with field errors.
 */
@Schema(name = "ResidentPhoneRequest", description = "Resident first-time phone registration request")
public record ResidentPhoneRequest(
		@Schema(nullable = true) String accessToken,
		@Schema(nullable = true) String phoneToken,
		@Schema(nullable = true) String phone) {

	@Override
	public String toString() {
		return "ResidentPhoneRequest[accessToken=[REDACTED], phoneToken=[REDACTED], phone=[REDACTED]]";
	}
}
