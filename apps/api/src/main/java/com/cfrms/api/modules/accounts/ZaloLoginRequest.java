package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body for {@code POST /api/v1/auth/zalo} (Story 1.8 / FR-1, AD-6).
 * Only {@code accessToken} is permitted; unknown fields such as {@code id} or {@code zaloId}
 * are rejected with HTTP 400 {@code MALFORMED_REQUEST} by the strict JsonMapper.
 */
@Schema(name = "ZaloLoginRequest", description = "Zalo Mini App user access token authentication request")
public record ZaloLoginRequest(
	@NotBlank(message = "Thiếu accessToken Zalo.")
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	String accessToken
) {

	@Override
	public String toString() {
		return "ZaloLoginRequest[accessToken=[REDACTED]]";
	}
}
