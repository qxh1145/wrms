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
 * claim in short TX 1, call {@link PushClient#sendBatch} outside any transaction, then record
 * {@code pushed_at}, retry backoff, abandonment, and invalid token removal in short TX 2
 * (Story 0.11 / AD-10 rule 4, AD-13 rule 6).
 */
@Service
public class NotificationPushUseCase {

	private final ScanningJobExecutor jobExecutor;
	private final NotificationService notificationService;
	private final PushClient pushClient;
	private final Clock clock;
	private final Duration pushLease;
	private final Duration pushMaxAge;
	private final int pushMaxAttempts;
	private final Duration pushInitialBackoff;

	public NotificationPushUseCase(
		ScanningJobExecutor jobExecutor,
		NotificationService notificationService,
		PushClient pushClient,
		Clock clock,
		@Value("${cfrms.jobs.push-lease:2m}") Duration pushLease,
		@Value("${cfrms.jobs.push-max-age:24h}") Duration pushMaxAge,
		@Value("${cfrms.jobs.push-max-attempts:5}") int pushMaxAttempts,
		@Value("${cfrms.jobs.push-initial-backoff:30s}") Duration pushInitialBackoff
	) {
		this.jobExecutor = jobExecutor;
		this.notificationService = notificationService;
		this.pushClient = pushClient;
		this.clock = clock;
		this.pushLease = pushLease;
		this.pushMaxAge = pushMaxAge;
		this.pushMaxAttempts = pushMaxAttempts;
		this.pushInitialBackoff = pushInitialBackoff;
	}

	public int pushPendingNotifications() {
		JobExecutionResult result = jobExecutor.executeThreeStep(
			JobAdvisoryLock.NOTIFICATION_PUSH,
			batchLimit -> notificationService.claimPendingPushBatch(batchLimit, pushLease, pushMaxAge),
			this::deliverOutsideTransaction,
			this::recordDeliveryResults
		);
		return result.processedCount();
	}

	private List<DeliveryOutcome> deliverOutsideTransaction(List<PendingPushNotification> batch) {
		if (batch.isEmpty()) {
			return List.of();
		}
		List<PushNotificationRequest> flatRequests = new ArrayList<>();
		List<Integer> itemIndices = new ArrayList<>();
		List<String> flatTokens = new ArrayList<>();

		for (int itemIdx = 0; itemIdx < batch.size(); itemIdx++) {
			PendingPushNotification item = batch.get(itemIdx);
			for (String token : item.deviceTokens()) {
				flatRequests.add(new PushNotificationRequest(
					item.notificationId(),
					item.type().name(),
					item.objectId(),
					item.type().defaultPushTitle(),
					item.type().isHighPriorityPush(),
					item.type().androidChannelId(),
					token
				));
				itemIndices.add(itemIdx);
				flatTokens.add(token);
			}
		}

		List<PushSendResult> sendResults = flatRequests.isEmpty()
			? List.of()
			: pushClient.sendBatch(flatRequests);

		boolean[] anySent = new boolean[batch.size()];
		boolean[] hasTransientError = new boolean[batch.size()];
		boolean[] hasPermanentError = new boolean[batch.size()];
		List<List<String>> invalidTokensPerItem = new ArrayList<>(batch.size());
		for (int i = 0; i < batch.size(); i++) {
			invalidTokensPerItem.add(new ArrayList<>());
		}

		for (int i = 0; i < flatRequests.size(); i++) {
			int itemIdx = itemIndices.get(i);
			PushSendResult result = i < sendResults.size()
				? sendResults.get(i)
				: PushSendResult.transientError("MISSING_SEND_RESULT");
			switch (result.status()) {
				case SENT -> anySent[itemIdx] = true;
				case INVALID_TOKEN -> invalidTokensPerItem.get(itemIdx).add(flatTokens.get(i));
				case PERMANENT_ERROR -> hasPermanentError[itemIdx] = true;
				case TRANSIENT_ERROR -> hasTransientError[itemIdx] = true;
			}
		}

		List<DeliveryOutcome> outcomes = new ArrayList<>(batch.size());
		for (int i = 0; i < batch.size(); i++) {
			PendingPushNotification item = batch.get(i);
			outcomes.add(new DeliveryOutcome(
				item.notificationId(),
				item.claimedUntil(),
				anySent[i],
				hasTransientError[i],
				hasPermanentError[i],
				List.copyOf(invalidTokensPerItem.get(i))
			));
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
			if (outcome.anySent() && !outcome.hasTransientError()) {
				if (notificationService.markPushedIfLeaseMatches(
					outcome.notificationId(),
					now,
					outcome.claimedUntil()
				)) {
					pushedCount++;
				}
			}
			else if (outcome.hasTransientError()) {
				notificationService.recordPushRetryOrAbandon(
					outcome.notificationId(),
					outcome.claimedUntil(),
					pushMaxAttempts,
					pushInitialBackoff,
					now
				);
			}
			else if (outcome.hasPermanentError()) {
				notificationService.abandonPush(outcome.notificationId(), outcome.claimedUntil(), now);
			}
			else {
				notificationService.releasePushClaim(outcome.notificationId());
			}
		}
		return pushedCount;
	}

	private record DeliveryOutcome(
		UUID notificationId,
		Instant claimedUntil,
		boolean anySent,
		boolean hasTransientError,
		boolean hasPermanentError,
		List<String> invalidTokens
	) {
	}
}
