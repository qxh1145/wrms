package com.cfrms.api.integrations.push;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.google.api.client.json.gson.GsonFactory;
import com.google.firebase.ErrorCode;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class FcmPushClientTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void buildsFcmHttpV1PayloadWithFixedTitleDataFieldsAndPriority() throws Exception {
		List<Message> captured = new ArrayList<>();
		FcmPushClient client = new FcmPushClient(message -> {
			captured.add(message);
			return "projects/test/messages/123";
		});

		UUID notificationId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();
		PushNotificationRequest normalRequest = new PushNotificationRequest(
			notificationId,
			"TASK_ASSIGNED",
			taskId,
			"Nhiệm vụ mới",
			false,
			"fcm-device-token-1"
		);

		PushSendResult result = client.send(normalRequest);
		assertThat(result.status()).isEqualTo(PushSendStatus.SENT);
		assertThat(result.messageId()).isEqualTo("projects/test/messages/123");
		assertThat(captured).hasSize(1);

		JsonNode json = jsonMapper.readTree(GsonFactory.getDefaultInstance().toString(captured.getFirst()));
		assertThat(json.path("token").asString()).isEqualTo("fcm-device-token-1");
		assertThat(json.path("notification").path("title").asString()).isEqualTo("Nhiệm vụ mới");
		assertThat(json.path("notification").path("body").isMissingNode()).isTrue();
		assertThat(json.path("data").path("notificationId").asString()).isEqualTo(notificationId.toString());
		assertThat(json.path("data").path("type").asString()).isEqualTo("TASK_ASSIGNED");
		assertThat(json.path("data").path("objectId").asString()).isEqualTo(taskId.toString());
		assertThat(json.path("data").path("title").asString()).isEqualTo("Nhiệm vụ mới");
		assertThat(json.path("android").path("priority").asString()).isEqualTo("normal");

		PushNotificationRequest urgentRequest = new PushNotificationRequest(
			UUID.randomUUID(),
			"TASK_ON_HOLD",
			taskId,
			"Dừng xử lý, không tiếp xúc chất thải, rời hiện trường",
			true,
			"fcm-device-token-2"
		);
		client.send(urgentRequest);
		JsonNode urgentJson = jsonMapper.readTree(GsonFactory.getDefaultInstance().toString(captured.get(1)));
		assertThat(urgentJson.path("android").path("priority").asString()).isEqualTo("high");
	}

	@Test
	void classifiesExpiredAndInvalidTokensAsInvalidTokenWhileKeepingTransientFailuresRetryable() {
		UUID notificationId = UUID.randomUUID();
		UUID objectId = UUID.randomUUID();
		PushNotificationRequest request = new PushNotificationRequest(
			notificationId,
			"SYSTEM_TEST",
			objectId,
			"Thông báo hệ thống",
			false,
			"bad-token"
		);

		assertStatusForCode(request, MessagingErrorCode.UNREGISTERED, "Requested entity was not found.", PushSendStatus.INVALID_TOKEN);
		assertStatusForCode(request, MessagingErrorCode.SENDER_ID_MISMATCH, "Mismatched sender", PushSendStatus.INVALID_TOKEN);
		assertStatusForCode(
			request,
			MessagingErrorCode.INVALID_ARGUMENT,
			"The registration token is not a valid FCM registration token",
			PushSendStatus.INVALID_TOKEN
		);
		assertStatusForCode(request, MessagingErrorCode.UNAVAILABLE, "Backend unavailable", PushSendStatus.TRANSIENT_ERROR);
		assertStatusForCode(request, MessagingErrorCode.INTERNAL, "Internal error", PushSendStatus.TRANSIENT_ERROR);
	}

	private static void assertStatusForCode(
		PushNotificationRequest request,
		MessagingErrorCode messagingErrorCode,
		String message,
		PushSendStatus expectedStatus
	) {
		FirebaseMessagingException ex = mock(FirebaseMessagingException.class);
		when(ex.getMessagingErrorCode()).thenReturn(messagingErrorCode);
		when(ex.getErrorCode()).thenReturn(ErrorCode.INVALID_ARGUMENT);
		when(ex.getMessage()).thenReturn(message);

		FcmPushClient client = new FcmPushClient(msg -> {
			throw ex;
		});
		PushSendResult result = client.send(request);
		assertThat(result.status()).isEqualTo(expectedStatus);
	}
}
