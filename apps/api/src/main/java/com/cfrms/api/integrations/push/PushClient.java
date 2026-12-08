package com.cfrms.api.integrations.push;

import java.util.List;

/**
 * Outbound push notification client (AD-10). Implementations execute strictly outside database transactions.
 */
public interface PushClient {

	PushSendResult send(PushNotificationRequest request);

	default List<PushSendResult> sendBatch(List<PushNotificationRequest> requests) {
		if (requests == null || requests.isEmpty()) {
			return List.of();
		}
		return requests.stream().map(this::send).toList();
	}
}
