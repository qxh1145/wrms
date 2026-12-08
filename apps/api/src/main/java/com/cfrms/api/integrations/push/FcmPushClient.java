package com.cfrms.api.integrations.push;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.SendResponse;

/**
 * Firebase Admin SDK implementation sending notifications via FCM HTTP v1 (R1 item 7,
 * AD-10 rule 5 &amp; rule 6). Device tokens are intentionally preserved in v1 (M15).
 */
public class FcmPushClient implements PushClient {

	private static final Logger log = LoggerFactory.getLogger(FcmPushClient.class);
	private static final int MAX_FCM_BATCH_SIZE = 500;

	private final FcmTransport transport;

	public FcmPushClient(FirebaseMessaging firebaseMessaging) {
		Objects.requireNonNull(firebaseMessaging, "firebaseMessaging");
		this(new FcmTransport() {
			@Override
			public String send(Message message) throws FirebaseMessagingException {
				return firebaseMessaging.send(message);
			}

			@Override
			public BatchResponse sendEach(List<Message> messages) throws FirebaseMessagingException {
				return firebaseMessaging.sendEach(messages);
			}
		});
	}

	FcmPushClient(FcmTransport transport) {
		this.transport = Objects.requireNonNull(transport, "transport");
	}

	@Override
	public PushSendResult send(PushNotificationRequest request) {
		Objects.requireNonNull(request, "request");
		Message message = buildMessage(request);
		try {
			String messageId = transport.send(message);
			return PushSendResult.sent(messageId);
		}
		catch (FirebaseMessagingException ex) {
			return mapException(ex, request);
		}
		catch (RuntimeException ex) {
			return mapUnexpectedException(ex, request);
		}
	}

	@Override
	public List<PushSendResult> sendBatch(List<PushNotificationRequest> requests) {
		if (requests == null || requests.isEmpty()) {
			return List.of();
		}
		List<PushSendResult> results = new ArrayList<>(requests.size());
		for (int offset = 0; offset < requests.size(); offset += MAX_FCM_BATCH_SIZE) {
			List<PushNotificationRequest> chunk = requests.subList(
				offset,
				Math.min(offset + MAX_FCM_BATCH_SIZE, requests.size())
			);
			List<Message> messages = chunk.stream().map(this::buildMessage).toList();
			try {
				BatchResponse batchResponse = transport.sendEach(messages);
				List<SendResponse> responses = batchResponse != null ? batchResponse.getResponses() : List.of();
				for (int i = 0; i < chunk.size(); i++) {
					PushNotificationRequest request = chunk.get(i);
					SendResponse itemResponse = i < responses.size() ? responses.get(i) : null;
					if (itemResponse == null) {
						results.add(PushSendResult.transientError("MISSING_BATCH_RESPONSE"));
					}
					else if (itemResponse.isSuccessful()) {
						results.add(PushSendResult.sent(itemResponse.getMessageId()));
					}
					else if (itemResponse.getException() != null) {
						results.add(mapException(itemResponse.getException(), request));
					}
					else {
						results.add(PushSendResult.transientError("UNKNOWN_BATCH_FAILURE"));
					}
				}
			}
			catch (FirebaseMessagingException ex) {
				for (PushNotificationRequest request : chunk) {
					results.add(mapException(ex, request));
				}
			}
			catch (RuntimeException ex) {
				for (PushNotificationRequest request : chunk) {
					results.add(mapUnexpectedException(ex, request));
				}
			}
		}
		return List.copyOf(results);
	}

	Message buildMessage(PushNotificationRequest request) {
		AndroidConfig.Priority androidPriority = request.highPriority()
			? AndroidConfig.Priority.HIGH
			: AndroidConfig.Priority.NORMAL;

		return Message.builder()
			.setToken(request.deviceToken())
			.putData("notificationId", request.notificationId().toString())
			.putData("type", request.type())
			.putData("objectId", request.objectId().toString())
			.putData("title", request.title())
			.setNotification(Notification.builder().setTitle(request.title()).build())
			.setAndroidConfig(AndroidConfig.builder()
				.setPriority(androidPriority)
				.setNotification(AndroidNotification.builder()
					.setChannelId(request.androidChannelId())
					.build())
				.build())
			.build();
	}

	private PushSendResult mapException(FirebaseMessagingException ex, PushNotificationRequest request) {
		MessagingErrorCode messagingCode = ex.getMessagingErrorCode();
		if (messagingCode == MessagingErrorCode.UNREGISTERED || messagingCode == MessagingErrorCode.SENDER_ID_MISMATCH) {
			String errorCode = messagingCode.name();
			log.info(
				"FCM reported invalid/expired token for notificationId={} type={} errorCode={}",
				request.notificationId(),
				request.type(),
				errorCode
			);
			return PushSendResult.invalidToken(errorCode);
		}
		if (messagingCode == MessagingErrorCode.INVALID_ARGUMENT
			|| messagingCode == MessagingErrorCode.THIRD_PARTY_AUTH_ERROR) {
			String errorCode = messagingCode.name();
			log.error(
				"FCM permanent configuration or payload failure for notificationId={} type={} errorCode={}",
				request.notificationId(),
				request.type(),
				errorCode
			);
			return PushSendResult.permanentError(errorCode);
		}
		String errorCode = messagingCode != null
			? messagingCode.name()
			: (ex.getErrorCode() != null ? ex.getErrorCode().name() : "FCM_ERROR");
		log.warn(
			"FCM delivery failed for notificationId={} type={} errorCode={}",
			request.notificationId(),
			request.type(),
			errorCode
		);
		return PushSendResult.transientError(errorCode);
	}

	private PushSendResult mapUnexpectedException(RuntimeException ex, PushNotificationRequest request) {
		String errorCode = ex.getClass().getSimpleName();
		log.warn(
			"Unexpected error during FCM delivery for notificationId={} type={} errorCode={}",
			request.notificationId(),
			request.type(),
			errorCode
		);
		return PushSendResult.transientError(errorCode);
	}

	interface FcmTransport {
		String send(Message message) throws FirebaseMessagingException;

		BatchResponse sendEach(List<Message> messages) throws FirebaseMessagingException;
	}
}
