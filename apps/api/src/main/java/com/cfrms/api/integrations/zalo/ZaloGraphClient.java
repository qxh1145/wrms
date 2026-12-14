package com.cfrms.api.integrations.zalo;

/**
 * Client boundary for Zalo Graph identity verification (Story 1.8 / R1, AD-6).
 */
public interface ZaloGraphClient {

	/**
	 * Resolves the Zalo user {@code id} for {@code accessToken} via Zalo Graph {@code /v2.0/me}.
	 * Runs outside database transactions.
	 */
	ZaloIdentityResult fetchUserId(String accessToken);
}
