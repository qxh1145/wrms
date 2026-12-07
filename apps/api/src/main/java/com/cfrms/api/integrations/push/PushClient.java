package com.cfrms.api.integrations.push;

/**
 * Outbound push notification client (AD-10). Implementations run outside database transactions.
 */
public interface PushClient {

	PushSendResult send(PushNotificationRequest request);
}
