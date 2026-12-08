package com.cfrms.api.integrations.push;

/**
 * Delivery outcome for a single outbound FCM device token attempt.
 */
public enum PushSendStatus {
	SENT,
	INVALID_TOKEN,
	PERMANENT_ERROR,
	TRANSIENT_ERROR
}
