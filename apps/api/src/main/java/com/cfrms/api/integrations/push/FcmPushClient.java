package com.cfrms.api.integrations.push;

import java.util.Locale;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.Notification;

/**
 * Firebase Admin SDK implementation sending notifications via FCM HTTP v1 (R1 item 7,
 * AD-10 rule 5 &amp; rule 6). Device tokens are intentionally preserved in v1 (M15).
 */
public class FcmPushClient implements PushClient {

	private static final Logger log = LoggerFactory.getLogger(FcmPushClient.class);

	private final FcmMessageSender sender;

	public FcmPushClient(FirebaseMessaging firebaseMessaging) {
		this(Objects.requireNonNull(firebaseMessaging, "firebaseMessaging")::send);
	}

	FcmPushClient(FcmMessageSender sender) {
		this.sender = Objects.requireNonNull(sender, "sender");
	}

	@Override
	public PushSendResult send(PushNotificationRequest request) {
		Objects.requireNonNull(request, "request");
		Message message = buildMessage(request);
		try {
			String messageId = sender.send(message);
			return PushSendResult.sent(messageId);
		}
		catch (FirebaseMessagingException ex) {
			MessagingErrorCode messagingCode = ex.getMessagingErrorCode();
			if (isInvalidRegistrationToken(messagingCode, ex.getMessage())) {
				String errorCode = messagingCode != null ? messagingCode.name() : "INVALID_TOKEN";
				log.info(
					"FCM reported invalid/expired token for notificationId={} type={} errorCode={}",
					request.notificationId(),
					request.type(),
					errorCode
				);
				return PushSendResult.invalidToken(errorCode);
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
		catch (RuntimeException ex) {
			String errorCode = ex.getClass().getSimpleName();
			log.warn(
				"Unexpected error during FCM delivery for notificationId={} type={} errorCode={}",
				request.notificationId(),
				request.type(),
				errorCode
			);
			return PushSendResult.transientError(errorCode);
		}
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
			.setAndroidConfig(AndroidConfig.builder().setPriority(androidPriority).build())
			.build();
	}

	private static boolean isInvalidRegistrationToken(MessagingErrorCode code, String message) {
		if (code == MessagingErrorCode.UNREGISTERED || code == MessagingErrorCode.SENDER_ID_MISMATCH) {
			return true;
		}
		if (code == MessagingErrorCode.INVALID_ARGUMENT && message != null) {
			String lower = message.toLowerCase(Locale.ROOT);
			return lower.contains("registration token") || lower.contains("not a valid fcm");
		}
		return false;
	}

	@FunctionalInterface
	interface FcmMessageSender {
		String send(Message message) throws FirebaseMessagingException;
	}
}
