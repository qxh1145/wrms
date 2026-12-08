package com.cfrms.api.jobs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodic trigger for {@link NotificationPushUseCase} (AD-10 rule 4, AD-13, AD-27 rule 4).
 * Active only when both scheduled jobs and FCM push are enabled.
 */
@Component
@ConditionalOnExpression("'${cfrms.jobs.enabled:true}' == 'true' and '${cfrms.push.fcm.enabled:false}' == 'true'")
public class NotificationPushJob {

	private final NotificationPushUseCase useCase;

	public NotificationPushJob(NotificationPushUseCase useCase) {
		this.useCase = useCase;
	}

	@Scheduled(
		fixedDelayString = "${cfrms.jobs.notification-push-interval:15s}",
		initialDelayString = "${cfrms.jobs.initial-delay:10s}"
	)
	public void run() {
		useCase.pushPendingNotifications();
	}
}
