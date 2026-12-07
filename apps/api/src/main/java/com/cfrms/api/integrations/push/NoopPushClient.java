package com.cfrms.api.integrations.push;

/**
 * Fallback {@link PushClient} used when FCM credentials are not enabled in the current environment.
 * Always reports a transient failure so {@code pushed_at} stays null for later retry once configured.
 */
class NoopPushClient implements PushClient {

	@Override
	public PushSendResult send(PushNotificationRequest request) {
		return PushSendResult.transientError("FCM_NOT_CONFIGURED");
	}
}
