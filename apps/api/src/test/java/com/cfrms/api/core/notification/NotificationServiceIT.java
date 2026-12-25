package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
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
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.Role;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class NotificationServiceIT {

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@BeforeEach
	@AfterEach
	void cleanTables() {
		jdbcClient.sql("DELETE FROM notification").update();
		jdbcClient.sql("DELETE FROM device_token").update();
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void writeMethodsRejectCallsOutsideActiveTransaction() {
		UUID userId = UUID.randomUUID();
		UUID objectId = UUID.randomUUID();

		assertThatThrownBy(() -> notificationService.enqueue(
			userId,
			objectId,
			new NotificationParams.TaskAssignedParams(objectId)
		)).isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.claimPendingPushBatch(10, java.time.Duration.ofMinutes(1)))
			.isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.markPushed(UUID.randomUUID(), Instant.now()))
			.isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.releasePushClaim(UUID.randomUUID()))
			.isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.registerDeviceToken(userId, "token-no-tx"))
			.isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.removeDeviceToken("token-no-tx"))
			.isInstanceOf(IllegalTransactionStateException.class);

		assertThatThrownBy(() -> notificationService.removeDeviceTokensForUser(userId))
			.isInstanceOf(IllegalTransactionStateException.class);
	}

	@Test
	void enqueueDeduplicatesPerRecipientAndTypeInsideTransactionAndStoresStructuredParamsWithoutProse() {
		UUID recipientA = authProbeSupport.insertUser(Role.RESIDENT, "zalo-notif-a");
		UUID recipientB = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID groupId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID firstId = tx.execute(status -> {
			UUID id1 = notificationService.enqueue(
				recipientA,
				groupId,
				new NotificationParams.ReportStatusChangedParams(groupId, "IN_PROGRESS")
			);
			UUID id2 = notificationService.enqueue(
				recipientA,
				groupId,
				new NotificationParams.ReportStatusChangedParams(groupId, "COMPLETED")
			);
			assertThat(id2).isEqualTo(id1);

			// Different type for same recipient or same type for another recipient creates distinct rows.
			notificationService.enqueue(recipientA, taskId, new NotificationParams.TaskAssignedParams(taskId));
			notificationService.enqueue(
				recipientB,
				groupId,
				new NotificationParams.ReportStatusChangedParams(groupId, "IN_PROGRESS")
			);
			return id1;
		});

		Integer totalAfterFirstCommand = jdbcClient.sql("SELECT COUNT(*) FROM notification")
			.query(Integer.class)
			.single();
		assertThat(totalAfterFirstCommand).isEqualTo(3);

		Map<String, Object> dedupRow = jdbcClient.sql("""
			SELECT recipient_id, type, object_id, params::text AS params_text, read_at, pushed_at
			FROM notification
			WHERE id = :id
			""")
			.param("id", firstId)
			.query()
			.singleRow();
		assertThat(dedupRow.get("recipient_id")).isEqualTo(recipientA);
		assertThat(dedupRow.get("type")).isEqualTo("REPORT_STATUS_CHANGED");
		assertThat(dedupRow.get("object_id")).isEqualTo(groupId);
		assertThat(dedupRow.get("read_at")).isNull();
		assertThat(dedupRow.get("pushed_at")).isNull();

		JsonNode paramsNode = jsonMapper.readTree(dedupRow.get("params_text").toString());
		assertThat(paramsNode.path("reportGroupId").asString()).isEqualTo(groupId.toString());
		assertThat(paramsNode.path("statusCode").asString()).isEqualTo("COMPLETED");
		assertThat(paramsNode.has("message")).isFalse();
		assertThat(paramsNode.has("title")).isFalse();
		assertThat(paramsNode.has("body")).isFalse();
		assertThat(paramsNode.has("reason")).isFalse();
		assertThat(paramsNode.has("note")).isFalse();
		assertThat(paramsNode.has("name")).isFalse();
		assertThat(paramsNode.has("address")).isFalse();
		assertThat(paramsNode.has("phone")).isFalse();
		assertThat(paramsNode.has("storageKey")).isFalse();
		assertThat(paramsNode.has("fileKey")).isFalse();

		// A second command transaction inserts a fresh row for the same (recipient, type).
		tx.executeWithoutResult(status -> notificationService.enqueue(
			recipientA,
			groupId,
			new NotificationParams.ReportStatusChangedParams(groupId, "CLOSED")
		));

		Integer totalAfterSecondCommand = jdbcClient.sql("SELECT COUNT(*) FROM notification")
			.query(Integer.class)
			.single();
		assertThat(totalAfterSecondCommand).isEqualTo(4);
	}

	@Test
	void deviceTokenRegistersReassignsAcrossUsersAndDeletesCleanly() {
		UUID userA = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID userB = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		TransactionTemplate tx = new TransactionTemplate(transactionManager);

		UUID tokenId = tx.execute(status -> notificationService.registerDeviceToken(userA, "fcm-shared-device"));
		UUID reassignedId = tx.execute(status -> notificationService.registerDeviceToken(userB, "fcm-shared-device"));
		assertThat(reassignedId).isEqualTo(tokenId);

		List<UUID> owners = jdbcClient.sql("SELECT user_id FROM device_token WHERE token = 'fcm-shared-device'")
			.query(UUID.class)
			.list();
		assertThat(owners).containsExactly(userB);

		tx.executeWithoutResult(status -> notificationService.removeDeviceToken("fcm-shared-device"));
		Integer remaining = jdbcClient.sql("SELECT COUNT(*) FROM device_token")
			.query(Integer.class)
			.single();
		assertThat(remaining).isZero();
	}
}
