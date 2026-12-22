package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.notification.NotificationParams;
import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.notification.NotificationType;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.integrations.push.PushClient;
import com.cfrms.api.integrations.push.PushNotificationRequest;
import com.cfrms.api.integrations.push.PushSendResult;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class NotificationPushJobIT {

	@Autowired
	private NotificationPushUseCase notificationPushUseCase;

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private ApplicationContext applicationContext;

	@MockitoBean
	private PushClient pushClient;

	@BeforeEach
	@AfterEach
	void cleanAndReset() {
		reset(pushClient);
		jdbcClient.sql("DELETE FROM job_run").update();
		jdbcClient.sql("DELETE FROM notification").update();
		jdbcClient.sql("DELETE FROM device_token").update();
		jdbcClient.sql("UPDATE setting SET value = '50' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void pushesOnlyToRecipientsTokensSetsPushedAtAfterSendAndDeletesInvalidTokens() {
		UUID assignee1 = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID assignee2 = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID noTokenUser = authProbeSupport.insertUser(Role.RESIDENT, "zalo-no-token");
		UUID taskId = UUID.randomUUID();
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID notifForAssignee1 = tx.execute(status -> {
			notificationService.registerDeviceToken(assignee1, "token-valid-1a");
			notificationService.registerDeviceToken(assignee1, "token-expired-1b");
			notificationService.registerDeviceToken(assignee2, "token-other-user-2");
			UUID n1 = notificationService.enqueue(assignee1, taskId, new NotificationParams.TaskOnHoldParams(taskId));
			notificationService.enqueue(noTokenUser, UUID.randomUUID(), new NotificationParams.SystemTestParams("PING"));
			return n1;
		});

		List<String> sentTokens = new ArrayList<>();
		when(pushClient.sendBatch(anyList())).thenAnswer(invocation -> {
			List<PushNotificationRequest> requests = invocation.getArgument(0);
			assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
			Object pushedAtDuringExternalCall = jdbcClient.sql("SELECT pushed_at FROM notification WHERE id = :id")
				.param("id", notifForAssignee1)
				.query()
				.singleRow()
				.get("pushed_at");
			assertThat(pushedAtDuringExternalCall).isNull();

			List<PushSendResult> results = new ArrayList<>(requests.size());
			for (PushNotificationRequest req : requests) {
				assertThat(req.deviceToken()).isIn("token-valid-1a", "token-expired-1b");
				assertThat(req.highPriority()).isTrue();
				assertThat(req.androidChannelId()).isEqualTo(NotificationType.CHANNEL_HAZARD_URGENT);
				sentTokens.add(req.deviceToken());
				if ("token-expired-1b".equals(req.deviceToken())) {
					results.add(PushSendResult.invalidToken("UNREGISTERED"));
				}
				else {
					results.add(PushSendResult.sent("fcm-msg-1"));
				}
			}
			return results;
		});

		int pushed = notificationPushUseCase.pushPendingNotifications();
		assertThat(pushed).isEqualTo(1);
		assertThat(sentTokens).containsExactlyInAnyOrder("token-valid-1a", "token-expired-1b");

		Map<String, Object> pushedRow = jdbcClient.sql(
			"SELECT pushed_at, push_claimed_until FROM notification WHERE id = :id"
		).param("id", notifForAssignee1).query().singleRow();
		assertThat(pushedRow.get("pushed_at")).isNotNull();
		assertThat(pushedRow.get("push_claimed_until")).isNull();

		List<String> remainingTokens = jdbcClient.sql("SELECT token FROM device_token ORDER BY token ASC")
			.query(String.class)
			.list();
		assertThat(remainingTokens).containsExactly("token-other-user-2", "token-valid-1a");

		Integer unpushedWithoutToken = jdbcClient.sql(
			"SELECT COUNT(*) FROM notification WHERE recipient_id = :uid AND pushed_at IS NULL"
		).param("uid", noTokenUser).query(Integer.class).single();
		assertThat(unpushedWithoutToken).isEqualTo(1);

		Map<String, Object> jobRun = jdbcClient.sql(
			"SELECT job_name, status, processed_count FROM job_run"
		).query().singleRow();
		assertThat(jobRun.get("job_name")).isEqualTo("NOTIFICATION_PUSH");
		assertThat(jobRun.get("status")).isEqualTo("SUCCEEDED");
		assertThat(jobRun.get("processed_count")).isEqualTo(1);
	}

	@Test
	void multiDevicePartialTransientFailureDoesNotMarkPushedAndRetriesWithBackoff() {
		UUID assignee = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID taskId = UUID.randomUUID();
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID notifId = tx.execute(status -> {
			notificationService.registerDeviceToken(assignee, "device-primary");
			notificationService.registerDeviceToken(assignee, "device-secondary");
			return notificationService.enqueue(assignee, taskId, new NotificationParams.TaskOnHoldParams(taskId));
		});

		when(pushClient.sendBatch(anyList())).thenAnswer(invocation -> {
			List<PushNotificationRequest> requests = invocation.getArgument(0);
			List<PushSendResult> results = new ArrayList<>(requests.size());
			for (PushNotificationRequest req : requests) {
				if ("device-primary".equals(req.deviceToken())) {
					results.add(PushSendResult.sent("fcm-primary-ok"));
				}
				else {
					results.add(PushSendResult.transientError("UNAVAILABLE"));
				}
			}
			return results;
		});

		int firstAttempt = notificationPushUseCase.pushPendingNotifications();
		assertThat(firstAttempt).isZero();

		Map<String, Object> afterPartialFailure = jdbcClient.sql("""
			SELECT pushed_at, push_claimed_until, push_attempts, next_push_attempt_at, push_abandoned_at
			FROM notification
			WHERE id = :id
			""")
			.param("id", notifId)
			.query()
			.singleRow();
		assertThat(afterPartialFailure.get("pushed_at")).isNull();
		assertThat(afterPartialFailure.get("push_claimed_until")).isNull();
		assertThat(afterPartialFailure.get("push_attempts")).isEqualTo(1);
		assertThat(afterPartialFailure.get("next_push_attempt_at")).isNotNull();
		assertThat(afterPartialFailure.get("push_abandoned_at")).isNull();

		// Immediate run respects backoff window and does not call FCM before next_push_attempt_at.
		reset(pushClient);
		assertThat(notificationPushUseCase.pushPendingNotifications()).isZero();
		verifyNoInteractions(pushClient);

		// Once backoff elapses, both devices succeed and pushed_at is recorded.
		jdbcClient.sql("UPDATE notification SET next_push_attempt_at = :ts WHERE id = :id")
			.param("ts", OffsetDateTime.ofInstant(Instant.now().minusSeconds(5), ZoneOffset.UTC))
			.param("id", notifId)
			.update();

		when(pushClient.sendBatch(anyList())).thenAnswer(invocation -> {
			List<PushNotificationRequest> requests = invocation.getArgument(0);
			return requests.stream().map(r -> PushSendResult.sent("fcm-retry-ok")).toList();
		});

		int retryAttempt = notificationPushUseCase.pushPendingNotifications();
		assertThat(retryAttempt).isEqualTo(1);
		Object pushedAtAfterRetry = jdbcClient.sql("SELECT pushed_at FROM notification WHERE id = :id")
			.param("id", notifId)
			.query()
			.singleRow()
			.get("pushed_at");
		assertThat(pushedAtAfterRetry).isNotNull();
	}

	@Test
	void permanentFailureAndMaxAttemptsAbandonPoisonRowsWithoutStarvingNewerNotifications() {
		UUID assignee = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID permanentPoisonId = tx.execute(status -> {
			notificationService.registerDeviceToken(assignee, "token-poison-1");
			UUID taskId = UUID.randomUUID();
			return notificationService.enqueue(
				assignee,
				taskId,
				new NotificationParams.TaskAssignedParams(taskId)
			);
		});

		when(pushClient.sendBatch(anyList())).thenReturn(List.of(PushSendResult.permanentError("INVALID_ARGUMENT")));
		assertThat(notificationPushUseCase.pushPendingNotifications()).isZero();

		Map<String, Object> abandonedPermanent = jdbcClient.sql(
			"SELECT pushed_at, push_abandoned_at, push_attempts FROM notification WHERE id = :id"
		).param("id", permanentPoisonId).query().singleRow();
		assertThat(abandonedPermanent.get("pushed_at")).isNull();
		assertThat(abandonedPermanent.get("push_abandoned_at")).isNotNull();
		assertThat(abandonedPermanent.get("push_attempts")).isEqualTo(1);

		// Default cfrms.jobs.push-max-attempts is 5.
		UUID maxAttemptsTaskId = UUID.randomUUID();
		UUID maxAttemptsId = tx.execute(status -> notificationService.enqueue(
			assignee,
			maxAttemptsTaskId,
			new NotificationParams.TaskAssignedParams(maxAttemptsTaskId)
		));
		when(pushClient.sendBatch(anyList())).thenReturn(List.of(PushSendResult.transientError("UNAVAILABLE")));
		for (int i = 0; i < 5; i++) {
			jdbcClient.sql("UPDATE notification SET next_push_attempt_at = NULL WHERE id = :id")
				.param("id", maxAttemptsId)
				.update();
			assertThat(notificationPushUseCase.pushPendingNotifications()).isZero();
		}

		Map<String, Object> abandonedAfterMaxAttempts = jdbcClient.sql(
			"SELECT pushed_at, push_abandoned_at, push_attempts FROM notification WHERE id = :id"
		).param("id", maxAttemptsId).query().singleRow();
		assertThat(abandonedAfterMaxAttempts.get("pushed_at")).isNull();
		assertThat(abandonedAfterMaxAttempts.get("push_abandoned_at")).isNotNull();
		assertThat(abandonedAfterMaxAttempts.get("push_attempts")).isEqualTo(5);

		// A fresh notification is never starved by either abandoned row even with batch limit 1.
		jdbcClient.sql("UPDATE setting SET value = '1' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();
		UUID freshTaskId = UUID.randomUUID();
		UUID freshId = tx.execute(status -> notificationService.enqueue(
			assignee,
			freshTaskId,
			new NotificationParams.TaskAssignedParams(freshTaskId)
		));
		when(pushClient.sendBatch(anyList())).thenReturn(List.of(PushSendResult.sent("fcm-fresh-ok")));
		assertThat(notificationPushUseCase.pushPendingNotifications()).isEqualTo(1);
		Object freshPushedAt = jdbcClient.sql("SELECT pushed_at FROM notification WHERE id = :id")
			.param("id", freshId)
			.query()
			.singleRow()
			.get("pushed_at");
		assertThat(freshPushedAt).isNotNull();
	}

	@Test
	void skipsStaleNotificationsAndNoTokenRecipientsAndDisablesScheduledJobWhenFcmDisabled() {
		assertThat(applicationContext.getBeansOfType(NotificationPushJob.class)).isEmpty();

		UUID assignee = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID noTokenUser = authProbeSupport.insertUser(Role.RESIDENT, "zalo-only");
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID staleId = tx.execute(status -> {
			notificationService.registerDeviceToken(assignee, "token-stale-check");
			notificationService.enqueue(noTokenUser, UUID.randomUUID(), new NotificationParams.SystemTestParams("NO_TOKEN"));
			UUID staleTaskId = UUID.randomUUID();
			return notificationService.enqueue(
				assignee,
				staleTaskId,
				new NotificationParams.TaskAssignedParams(staleTaskId)
			);
		});

		// Age past default cfrms.jobs.push-max-age (24h).
		jdbcClient.sql("UPDATE notification SET created_at = :ts WHERE id = :id")
			.param("ts", OffsetDateTime.ofInstant(Instant.now().minus(25, ChronoUnit.HOURS), ZoneOffset.UTC))
			.param("id", staleId)
			.update();

		assertThat(notificationPushUseCase.pushPendingNotifications()).isZero();
		verifyNoInteractions(pushClient);

		jdbcClient.sql("UPDATE setting SET value = '2' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();

		for (int i = 0; i < 3; i++) {
			UUID targetId = UUID.randomUUID();
			tx.executeWithoutResult(status -> notificationService.enqueue(
				assignee,
				targetId,
				new NotificationParams.TaskAssignedParams(targetId)
			));
		}

		when(pushClient.sendBatch(anyList())).thenAnswer(invocation -> {
			List<PushNotificationRequest> requests = invocation.getArgument(0);
			return requests.stream().map(r -> PushSendResult.sent("fcm-batch")).toList();
		});

		assertThat(notificationPushUseCase.pushPendingNotifications()).isEqualTo(2);
		assertThat(notificationPushUseCase.pushPendingNotifications()).isEqualTo(1);
	}
}
