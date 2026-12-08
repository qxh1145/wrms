package com.cfrms.api.integrations.push;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.notification.NotificationType;
import com.google.api.client.json.gson.GsonFactory;
import com.google.firebase.ErrorCode;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.SendResponse;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class FcmPushClientTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void buildsFcmHttpV1PayloadWithFixedTitleDataFieldsChannelAndPriority() throws Exception {
		List<Message> captured = new ArrayList<>();
		FcmPushClient client = new FcmPushClient(new FcmPushClient.FcmTransport() {
			@Override
			public String send(Message message) {
				captured.add(message);
				return "projects/test/messages/123";
			}

			@Override
			public BatchResponse sendEach(List<Message> messages) {
				throw new UnsupportedOperationException();
			}
		});

		UUID notificationId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();
		PushNotificationRequest normalRequest = new PushNotificationRequest(
			notificationId,
			"TASK_ASSIGNED",
			taskId,
			"Nhiệm vụ mới",
			false,
			NotificationType.CHANNEL_TASK_DEFAULT,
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
		assertThat(json.path("android").path("notification").path("channel_id").asString())
			.isEqualTo(NotificationType.CHANNEL_TASK_DEFAULT);

		PushNotificationRequest urgentRequest = new PushNotificationRequest(
			UUID.randomUUID(),
			"TASK_ON_HOLD",
			taskId,
			"Dừng xử lý, không tiếp xúc chất thải, rời hiện trường",
			true,
			NotificationType.CHANNEL_HAZARD_URGENT,
			"fcm-device-token-2"
		);
		client.send(urgentRequest);
		JsonNode urgentJson = jsonMapper.readTree(GsonFactory.getDefaultInstance().toString(captured.get(1)));
		assertThat(urgentJson.path("android").path("priority").asString()).isEqualTo("high");
		assertThat(urgentJson.path("android").path("notification").path("channel_id").asString())
			.isEqualTo(NotificationType.CHANNEL_HAZARD_URGENT);
	}

	@Test
	void classifiesInvalidTokensPermanentFailuresAndTransientFailuresWithoutMessageHeuristics() {
		UUID notificationId = UUID.randomUUID();
		UUID objectId = UUID.randomUUID();
		PushNotificationRequest request = new PushNotificationRequest(
			notificationId,
			"SYSTEM_TEST",
			objectId,
			"Thông báo hệ thống",
			false,
			NotificationType.CHANNEL_TASK_DEFAULT,
			"bad-token"
		);

		assertStatusForCode(request, MessagingErrorCode.UNREGISTERED, PushSendStatus.INVALID_TOKEN);
		assertStatusForCode(request, MessagingErrorCode.SENDER_ID_MISMATCH, PushSendStatus.INVALID_TOKEN);
		assertStatusForCode(request, MessagingErrorCode.INVALID_ARGUMENT, PushSendStatus.PERMANENT_ERROR);
		assertStatusForCode(request, MessagingErrorCode.THIRD_PARTY_AUTH_ERROR, PushSendStatus.PERMANENT_ERROR);
		assertStatusForCode(request, MessagingErrorCode.QUOTA_EXCEEDED, PushSendStatus.TRANSIENT_ERROR);
		assertStatusForCode(request, MessagingErrorCode.UNAVAILABLE, PushSendStatus.TRANSIENT_ERROR);
		assertStatusForCode(request, MessagingErrorCode.INTERNAL, PushSendStatus.TRANSIENT_ERROR);
	}

	@Test
	void sendBatchMapsEachSendResponseThroughSendEach() {
		SendResponse okResp = mock(SendResponse.class);
		when(okResp.isSuccessful()).thenReturn(true);
		when(okResp.getMessageId()).thenReturn("projects/test/messages/1");

		FirebaseMessagingException unregistered = mock(FirebaseMessagingException.class);
		when(unregistered.getMessagingErrorCode()).thenReturn(MessagingErrorCode.UNREGISTERED);
		SendResponse expiredResp = mock(SendResponse.class);
		when(expiredResp.isSuccessful()).thenReturn(false);
		when(expiredResp.getException()).thenReturn(unregistered);

		FirebaseMessagingException invalidArg = mock(FirebaseMessagingException.class);
		when(invalidArg.getMessagingErrorCode()).thenReturn(MessagingErrorCode.INVALID_ARGUMENT);
		SendResponse permanentResp = mock(SendResponse.class);
		when(permanentResp.isSuccessful()).thenReturn(false);
		when(permanentResp.getException()).thenReturn(invalidArg);

		FirebaseMessagingException unavailable = mock(FirebaseMessagingException.class);
		when(unavailable.getMessagingErrorCode()).thenReturn(MessagingErrorCode.UNAVAILABLE);
		SendResponse transientResp = mock(SendResponse.class);
		when(transientResp.isSuccessful()).thenReturn(false);
		when(transientResp.getException()).thenReturn(unavailable);

		FcmPushClient client = new FcmPushClient(new FcmPushClient.FcmTransport() {
			@Override
			public String send(Message message) {
				throw new UnsupportedOperationException();
			}

			@Override
			public BatchResponse sendEach(List<Message> messages) {
				assertThat(messages).hasSize(4);
				return new BatchResponse() {
					@Override
					public List<SendResponse> getResponses() {
						return List.of(okResp, expiredResp, permanentResp, transientResp);
					}

					@Override
					public int getSuccessCount() {
						return 1;
					}

					@Override
					public int getFailureCount() {
						return 3;
					}
				};
			}
		});

		List<PushNotificationRequest> requests = List.of(
			sampleRequest("tok-1"),
			sampleRequest("tok-2"),
			sampleRequest("tok-3"),
			sampleRequest("tok-4")
		);

		List<PushSendResult> results = client.sendBatch(requests);
		assertThat(results).hasSize(4);
		assertThat(results.get(0)).isEqualTo(PushSendResult.sent("projects/test/messages/1"));
		assertThat(results.get(1).status()).isEqualTo(PushSendStatus.INVALID_TOKEN);
		assertThat(results.get(2).status()).isEqualTo(PushSendStatus.PERMANENT_ERROR);
		assertThat(results.get(3).status()).isEqualTo(PushSendStatus.TRANSIENT_ERROR);
	}

	private static PushNotificationRequest sampleRequest(String token) {
		return new PushNotificationRequest(
			UUID.randomUUID(),
			"TASK_ASSIGNED",
			UUID.randomUUID(),
			"Nhiệm vụ mới",
			false,
			NotificationType.CHANNEL_TASK_DEFAULT,
			token
		);
	}

	private static void assertStatusForCode(
		PushNotificationRequest request,
		MessagingErrorCode messagingErrorCode,
		PushSendStatus expectedStatus
	) {
		FirebaseMessagingException ex = mock(FirebaseMessagingException.class);
		when(ex.getMessagingErrorCode()).thenReturn(messagingErrorCode);
		when(ex.getErrorCode()).thenReturn(ErrorCode.INVALID_ARGUMENT);
		when(ex.getMessage()).thenReturn("The registration token error message should not override error code");

		FcmPushClient client = new FcmPushClient(new FcmPushClient.FcmTransport() {
			@Override
			public String send(Message message) throws FirebaseMessagingException {
				throw ex;
			}

			@Override
			public BatchResponse sendEach(List<Message> messages) {
				throw new UnsupportedOperationException();
			}
		});
		PushSendResult result = client.send(request);
		assertThat(result.status()).isEqualTo(expectedStatus);
	}
}
