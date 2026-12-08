package com.cfrms.api.integrations.push;

import java.util.Objects;

/**
 * Normalized outcome from sending one push notification to one device token.
 */
public record PushSendResult(
	PushSendStatus status,
	String messageId,
	String errorCode
) {

	public PushSendResult {
		Objects.requireNonNull(status, "status");
	}

	public static PushSendResult sent(String messageId) {
		return new PushSendResult(PushSendStatus.SENT, messageId, null);
	}

	public static PushSendResult invalidToken(String errorCode) {
		return new PushSendResult(PushSendStatus.INVALID_TOKEN, null, errorCode);
	}

	public static PushSendResult permanentError(String errorCode) {
		return new PushSendResult(PushSendStatus.PERMANENT_ERROR, null, errorCode);
	}

	public static PushSendResult transientError(String errorCode) {
		return new PushSendResult(PushSendStatus.TRANSIENT_ERROR, null, errorCode);
	}
}
