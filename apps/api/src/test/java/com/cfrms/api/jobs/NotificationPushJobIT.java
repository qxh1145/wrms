package com.cfrms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
		when(pushClient.send(any(PushNotificationRequest.class))).thenAnswer(invocation -> {
			PushNotificationRequest req = invocation.getArgument(0);
			assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
			Object pushedAtDuringExternalCall = jdbcClient.sql("SELECT pushed_at FROM notification WHERE id = :id")
				.param("id", notifForAssignee1)
				.query()
				.singleRow()
				.get("pushed_at");
			assertThat(pushedAtDuringExternalCall).isNull();

			assertThat(req.deviceToken()).isIn("token-valid-1a", "token-expired-1b");
			assertThat(req.highPriority()).isTrue();
			sentTokens.add(req.deviceToken());
			if ("token-expired-1b".equals(req.deviceToken())) {
				return PushSendResult.invalidToken("UNREGISTERED");
			}
			return PushSendResult.sent("fcm-msg-1");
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
	void transientFailureLeavesPushedAtNullAndAllowsSubsequentRetry() {
		UUID assignee = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID taskId = UUID.randomUUID();
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID notifId = tx.execute(status -> {
			notificationService.registerDeviceToken(assignee, "token-retry-1");
			return notificationService.enqueue(assignee, taskId, new NotificationParams.TaskAssignedParams(taskId));
		});

		when(pushClient.send(any(PushNotificationRequest.class)))
			.thenReturn(PushSendResult.transientError("UNAVAILABLE"))
			.thenReturn(PushSendResult.sent("fcm-msg-retry-ok"));

		int firstAttempt = notificationPushUseCase.pushPendingNotifications();
		assertThat(firstAttempt).isZero();
		Map<String, Object> afterFailure = jdbcClient.sql(
			"SELECT pushed_at, push_claimed_until FROM notification WHERE id = :id"
		).param("id", notifId).query().singleRow();
		assertThat(afterFailure.get("pushed_at")).isNull();
		assertThat(afterFailure.get("push_claimed_until")).isNull();

		int secondAttempt = notificationPushUseCase.pushPendingNotifications();
		assertThat(secondAttempt).isEqualTo(1);
		Object pushedAtAfterRetry = jdbcClient.sql("SELECT pushed_at FROM notification WHERE id = :id")
			.param("id", notifId)
			.query()
			.singleRow()
			.get("pushed_at");
		assertThat(pushedAtAfterRetry).isNotNull();
	}

	@Test
	void skipsFcmCallWhenRecipientHasNoDeviceTokensAndHonorsBatchLimitSetting() {
		UUID noTokenUser = authProbeSupport.insertUser(Role.RESIDENT, "zalo-only");
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.executeWithoutResult(status -> notificationService.enqueue(
			noTokenUser,
			UUID.randomUUID(),
			new NotificationParams.SystemTestParams("NO_TOKEN")
		));

		int nonePushed = notificationPushUseCase.pushPendingNotifications();
		assertThat(nonePushed).isZero();
		verifyNoInteractions(pushClient);

		UUID assignee = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		jdbcClient.sql("UPDATE setting SET value = '2' WHERE key = :key")
			.param("key", SettingKey.JOB_BATCH_LIMIT.key())
			.update();

		tx.executeWithoutResult(status -> notificationService.registerDeviceToken(assignee, "token-batch-1"));
		for (int i = 0; i < 3; i++) {
			UUID targetId = UUID.randomUUID();
			tx.executeWithoutResult(status -> notificationService.enqueue(
				assignee,
				targetId,
				new NotificationParams.TaskAssignedParams(targetId)
			));
		}

		when(pushClient.send(any(PushNotificationRequest.class))).thenReturn(PushSendResult.sent("fcm-batch"));

		int batchOne = notificationPushUseCase.pushPendingNotifications();
		assertThat(batchOne).isEqualTo(2);
		verify(pushClient, times(2)).send(any(PushNotificationRequest.class));

		int batchTwo = notificationPushUseCase.pushPendingNotifications();
		assertThat(batchTwo).isEqualTo(1);
	}
}
