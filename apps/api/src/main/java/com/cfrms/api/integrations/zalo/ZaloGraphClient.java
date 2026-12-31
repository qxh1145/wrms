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

	/**
	 * Exchanges a one-time phone {@code code} from Mini App {@code getPhoneNumber} via
	 * {@code GET /v2.0/me/info}. Returns the raw Graph {@code number}; does not normalize.
	 * Runs outside database transactions. Never logs tokens or the phone number.
	 */
	ZaloPhoneResult fetchPhoneNumber(String accessToken, String phoneToken);
}
