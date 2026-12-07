package com.cfrms.api.jobs;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.notification.PendingPushNotification;
import com.cfrms.api.integrations.push.PushClient;
import com.cfrms.api.integrations.push.PushNotificationRequest;
import com.cfrms.api.integrations.push.PushSendResult;
import com.cfrms.api.integrations.push.PushSendStatus;

/**
 * Delivers pending notifications via FCM HTTP v1 using the strict three-step execution model:
 * claim in short TX 1, call FCM outside any transaction, then record {@code pushed_at} and remove
 * invalidated tokens in short TX 2 (Story 0.11 / AD-10 rule 4, AD-13 rule 6).
 */
@Service
public class NotificationPushUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final NotificationService notificationService;
	private final PushClient pushClient;
	private final Clock clock;
	private final Duration pushLease;

	public NotificationPushUseCase(
		ScanningJobExecutor jobExecutor,
		NotificationService notificationService,
		PushClient pushClient,
		Clock clock,
		@Value("${cfrms.jobs.push-lease:2m}") Duration pushLease
	) {
		this.jobExecutor = jobExecutor;
		this.notificationService = notificationService;
		this.pushClient = pushClient;
		this.clock = clock;
		this.pushLease = pushLease;
	}

	public int pushPendingNotifications() {
		JobExecutionResult result = jobExecutor.executeThreeStep(
			JobAdvisoryLock.NOTIFICATION_PUSH,
			batchLimit -> notificationService.claimPendingPushBatch(batchLimit, pushLease),
			this::deliverOutsideTransaction,
			this::recordDeliveryResults
		);
		return result.processedCount();
	}

	private List<DeliveryOutcome> deliverOutsideTransaction(List<PendingPushNotification> batch) {
		if (batch.isEmpty()) {
			return List.of();
		}
		List<DeliveryOutcome> outcomes = new ArrayList<>(batch.size());
		for (PendingPushNotification item : batch) {
			boolean anySent = false;
			List<String> invalidTokens = new ArrayList<>();
			for (String token : item.deviceTokens()) {
				PushNotificationRequest request = new PushNotificationRequest(
					item.notificationId(),
					item.type().name(),
					item.objectId(),
					item.type().defaultPushTitle(),
					item.type().isHighPriorityPush(),
					token
				);
				PushSendResult sendResult = pushClient.send(request);
				if (sendResult.status() == PushSendStatus.SENT) {
					anySent = true;
				}
				else if (sendResult.status() == PushSendStatus.INVALID_TOKEN) {
					invalidTokens.add(token);
				}
			}
			outcomes.add(new DeliveryOutcome(item.notificationId(), anySent, List.copyOf(invalidTokens)));
		}
		return List.copyOf(outcomes);
	}

	private int recordDeliveryResults(List<DeliveryOutcome> outcomes) {
		if (outcomes.isEmpty()) {
			return 0;
		}
		Instant now = Instant.now(clock);
		int pushedCount = 0;
		for (DeliveryOutcome outcome : outcomes) {
			for (String invalidToken : outcome.invalidTokens()) {
				notificationService.removeDeviceToken(invalidToken);
			}
			if (outcome.anySent()) {
				notificationService.markPushed(outcome.notificationId(), now);
				pushedCount++;
			}
			else {
				notificationService.releasePushClaim(outcome.notificationId());
			}
		}
		return pushedCount;
	}

	private record DeliveryOutcome(UUID notificationId, boolean anySent, List<String> invalidTokens) {
	}
}
