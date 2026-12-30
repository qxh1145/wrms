package com.cfrms.api.modules.accounts;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response body for {@code POST /api/v1/auth/zalo} containing the opaque Mini App Bearer
 * token and authenticated resident profile (Story 1.8 / FR-1, AD-5).
 */
@Schema(name = "ZaloLoginResponse", description = "Mini App resident session token and profile summary")
public record ZaloLoginResponse(
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	String token,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	Instant expiresAt,
	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	MeResponse user
) {

	@Override
	public String toString() {
		return "ZaloLoginResponse[token=[REDACTED], expiresAt=" + expiresAt + ", user=" + user + "]";
	}
}
