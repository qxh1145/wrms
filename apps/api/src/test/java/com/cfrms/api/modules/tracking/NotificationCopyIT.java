package com.cfrms.api.modules.tracking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.notification.NotificationCopy;
import com.cfrms.api.core.notification.NotificationCopyContractVerifier;
import com.cfrms.api.core.notification.NotificationCopyEngine;
import com.cfrms.api.core.notification.NotificationCopyEntry;
import com.cfrms.api.core.notification.NotificationObjectSnapshot;
import com.cfrms.api.core.notification.NotificationParams;
import com.cfrms.api.core.notification.NotificationParamsCodec;
import com.cfrms.api.core.notification.NotificationPrefix;
import com.cfrms.api.core.notification.NotificationRowData;
import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.notification.NotificationType;
import com.cfrms.api.core.scope.ScopePredicate;
import com.cfrms.api.core.scope.ScopedJdbcReader;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
class NotificationCopyIT {

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private NotificationParamsCodec notificationParamsCodec;

	@Autowired
	private NotificationCopyEngine notificationCopyEngine;

	@Autowired
	private ResidentNotificationCopyBuilder residentCopyBuilder;

	@Autowired
	private AssigneeNotificationCopyBuilder assigneeCopyBuilder;

	@Autowired
	private OfficerNotificationCopyBuilder officerCopyBuilder;

	@Autowired
	private ScopedJdbcReader scopedJdbcReader;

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
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void springWiredEngineCodecAndRoleBoundariesFailClosed() {
		assertThat(notificationCopyEngine.registeredEntries())
			.extracting(NotificationCopyEntry::type)
			.containsExactlyInAnyOrder(
				NotificationType.REPORT_STATUS_CHANGED,
				NotificationType.TASK_ASSIGNED,
				NotificationType.TASK_ON_HOLD
			)
			.doesNotContain(NotificationType.SYSTEM_TEST);
		assertThat(notificationCopyEngine.registeredEntriesFor(NotificationPrefix.OFFICER)).isEmpty();
		NotificationCopyContractVerifier.verify(notificationCopyEngine.registeredEntries());

		// Verify Spring-wired codec rejects injected unknown prose/PII fields.
		UUID groupId = UUID.randomUUID();
		String injected = "{\"reportGroupId\":\"" + groupId + "\",\"statusCode\":\"REJECTED\",\"reason\":\"leak\"}";
		assertThatThrownBy(() -> notificationParamsCodec.deserialize(NotificationType.REPORT_STATUS_CHANGED, injected))
			.isInstanceOf(JacksonException.class);

		// Verify enqueue rejects mismatched objectId vs params.targetObjectId().
		UUID userId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-mismatch");
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		assertThatThrownBy(() -> tx.executeWithoutResult(status -> notificationService.enqueue(
			userId,
			UUID.randomUUID(),
			new NotificationParams.ReportStatusChangedParams(groupId, "RECEIVED")
		)))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("targetObjectId");

		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		UUID leaderId = authProbeSupport.insertUser(Role.WARD_LEADER);
		UUID adminId = authProbeSupport.insertUser(Role.ADMIN);
		UUID assigneeId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);

		AuthenticatedActor leader = new AuthenticatedActor(leaderId, Role.WARD_LEADER, ClientType.WEB, UUID.randomUUID());
		AuthenticatedActor admin = new AuthenticatedActor(adminId, Role.ADMIN, ClientType.WEB, UUID.randomUUID());
		AuthenticatedActor resident = new AuthenticatedActor(userId, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		AuthenticatedActor assignee = new AuthenticatedActor(assigneeId, Role.TASK_ASSIGNEE, ClientType.MOBILE, UUID.randomUUID());

		for (AuthenticatedActor forbidden : List.of(leader, admin, resident, assignee)) {
			assertThatThrownBy(() -> NotificationPrefix.OFFICER.recipientScope(forbidden, "n.recipient_id"))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.FORBIDDEN);
		}

		AuthenticatedActor officer = new AuthenticatedActor(officerId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID());
		ScopePredicate officerScope = NotificationPrefix.OFFICER.recipientScope(officer, "n.recipient_id");
		assertThat(queryScopedRows(officerScope)).isEmpty();
		assertThat(officerCopyBuilder).isNotNull();
	}

	@Test
	void rendersPersistedRowsAcrossPrefixesAndFailsClosedOnInjectedJsonb() {
		UUID residentA = authProbeSupport.insertUser(Role.RESIDENT, "zalo-copy-a");
		UUID residentB = authProbeSupport.insertUser(Role.RESIDENT, "zalo-copy-b");
		UUID residentC = authProbeSupport.insertUser(Role.RESIDENT, "zalo-copy-c");
		UUID assigneeA = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID assigneeB = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		UUID groupRejected = UUID.randomUUID();
		UUID groupCompleted = UUID.randomUUID();
		UUID groupClosed = UUID.randomUUID();
		UUID taskOnHold = UUID.randomUUID();
		UUID taskAssigned = UUID.randomUUID();
		Instant readTimestamp = Instant.parse("2026-12-23T02:00:00Z");

		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		UUID rejectedId = tx.execute(status -> {
			UUID createdRejectedId = notificationService.enqueue(
				residentA,
				groupRejected,
				new NotificationParams.ReportStatusChangedParams(groupRejected, "REJECTED")
			);
			notificationService.enqueue(
				residentB,
				groupCompleted,
				new NotificationParams.ReportStatusChangedParams(groupCompleted, "COMPLETED")
			);
			notificationService.enqueue(
				residentC,
				groupClosed,
				new NotificationParams.ReportStatusChangedParams(groupClosed, "CLOSED")
			);
			notificationService.enqueue(
				residentC,
				UUID.randomUUID(),
				new NotificationParams.SystemTestParams("PING")
			);
			notificationService.enqueue(
				assigneeA,
				taskOnHold,
				new NotificationParams.TaskOnHoldParams(taskOnHold)
			);
			notificationService.enqueue(
				assigneeB,
				taskAssigned,
				new NotificationParams.TaskAssignedParams(taskAssigned)
			);
			return createdRejectedId;
		});
		jdbcClient.sql("UPDATE notification SET read_at = :readAt WHERE id = :id")
			.param("readAt", OffsetDateTime.ofInstant(readTimestamp, ZoneOffset.UTC))
			.param("id", rejectedId)
			.update();

		// Stored JSONB params must contain only machine fields, never prose/PII/file keys.
		List<String> storedParams = jdbcClient.sql("SELECT params::text FROM notification")
			.query(String.class)
			.list();
		assertThat(storedParams).hasSize(6);
		for (String rawJson : storedParams) {
			JsonNode node = jsonMapper.readTree(rawJson);
			for (String forbiddenKey : List.of("reason", "note", "title", "body", "address", "phone", "name", "storageKey")) {
				assertThat(node.has(forbiddenKey)).isFalse();
			}
		}

		// Resident A sees only REJECTED row with mapped read_at.
		AuthenticatedActor actorA = new AuthenticatedActor(residentA, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		List<NotificationRowData> residentARows = queryScopedRows(NotificationPrefix.RESIDENT.recipientScope(actorA, "n.recipient_id"));
		assertThat(residentARows).hasSize(1);
		assertThat(residentARows.get(0).readAt()).isEqualTo(readTimestamp);

		NotificationCopy visibleRejected = residentCopyBuilder.render(
			actorA,
			residentARows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(
				Map.of(ResidentNotificationCopyBuilder.ATTR_REJECTION_REASON, "Thiếu thông tin vị trí.")
			)
		);
		assertThat(visibleRejected.body()).contains("Thiếu thông tin vị trí.").doesNotContain("..");

		// AD-15 rule 2 & Story 9.4: REJECTED reports have hiddenAt set on rejection,
		// so Hidden snapshot carrying allowed rejectionReason still displays it without images.
		NotificationCopy hiddenRejected = residentCopyBuilder.render(
			actorA,
			residentARows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.hidden(
				Map.of(ResidentNotificationCopyBuilder.ATTR_REJECTION_REASON, "Thiếu thông tin vị trí.")
			)
		);
		assertThat(hiddenRejected.title()).isEqualTo("Phản ánh bị từ chối");
		assertThat(hiddenRejected.body())
			.isEqualTo("Phản ánh của bạn đã bị từ chối. Lý do: Thiếu thông tin vị trí.");
		assertThat(hiddenRejected.imageUrls()).isEmpty();
		assertThat(hiddenRejected.targetAccessible()).isTrue();

		NotificationCopy outOfScopeRejected = residentCopyBuilder.render(
			actorA,
			residentARows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.outOfScope()
		);
		assertThat(outOfScopeRejected.body()).doesNotContain("Thiếu thông tin vị trí");
		assertThat(outOfScopeRejected.imageUrls()).isEmpty();
		assertThat(outOfScopeRejected.targetAccessible()).isFalse();

		// Resident B sees COMPLETED row with signed URL when visible and empty URLs when hidden/out-of-scope.
		AuthenticatedActor actorB = new AuthenticatedActor(residentB, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		List<NotificationRowData> residentBRows = queryScopedRows(NotificationPrefix.RESIDENT.recipientScope(actorB, "n.recipient_id"));
		assertThat(residentBRows).hasSize(1);
		String signedUrl = "https://demo.example.vn/api/v1/files/after-result?sig=ok";
		assertThat(residentCopyBuilder.render(
			actorB,
			residentBRows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(Map.of(), List.of(signedUrl))
		).imageUrls()).containsExactly(signedUrl);
		assertThat(residentCopyBuilder.render(
			actorB,
			residentBRows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.hidden()
		).imageUrls()).isEmpty();

		// Resident C sees CLOSED row and unregistered SYSTEM_TEST row.
		AuthenticatedActor actorC = new AuthenticatedActor(residentC, Role.RESIDENT, ClientType.MINI_APP, UUID.randomUUID());
		List<NotificationRowData> residentCRows = queryScopedRows(NotificationPrefix.RESIDENT.recipientScope(actorC, "n.recipient_id"));
		assertThat(residentCRows).hasSize(2);
		NotificationRowData closedRow = residentCRows.stream()
			.filter(r -> r.type() == NotificationType.REPORT_STATUS_CHANGED)
			.findFirst()
			.orElseThrow();
		NotificationRowData sysTestRow = residentCRows.stream()
			.filter(r -> r.type() == NotificationType.SYSTEM_TEST)
			.findFirst()
			.orElseThrow();
		assertThat(residentCopyBuilder.render(
			actorC,
			closedRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(
				Map.of(ResidentNotificationCopyBuilder.ATTR_CLOSURE_NOTE, "Ngoài địa bàn phường")
			)
		).body()).contains("Ngoài thẩm quyền của phường", "Ngoài địa bàn phường", "1022");
		assertThat(residentCopyBuilder.render(
			actorC,
			closedRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(Map.of())
		).body()).contains("Ngoài thẩm quyền của phường", "1022").doesNotContain("Ghi chú:");
		NotificationCopy sysCopy = residentCopyBuilder.render(
			actorC,
			sysTestRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(Map.of("x", "leak"))
		);
		assertThat(sysCopy.title()).isEqualTo("Thông báo");
		assertThat(sysCopy.body()).doesNotContain("leak");
		assertThat(sysCopy.imageUrls()).isEmpty();

		// Assignee isolation: A sees only TASK_ON_HOLD, B sees only TASK_ASSIGNED.
		AuthenticatedActor assigneeActorA = new AuthenticatedActor(assigneeA, Role.TASK_ASSIGNEE, ClientType.MOBILE, UUID.randomUUID());
		List<NotificationRowData> assigneeARows = queryScopedRows(NotificationPrefix.ASSIGNEE.recipientScope(assigneeActorA, "n.recipient_id"));
		assertThat(assigneeARows).hasSize(1);
		assertThat(assigneeCopyBuilder.render(
			assigneeActorA,
			assigneeARows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.outOfScope()
		).title()).isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);

		AuthenticatedActor assigneeActorB = new AuthenticatedActor(assigneeB, Role.TASK_ASSIGNEE, ClientType.MOBILE, UUID.randomUUID());
		List<NotificationRowData> assigneeBRows = queryScopedRows(NotificationPrefix.ASSIGNEE.recipientScope(assigneeActorB, "n.recipient_id"));
		assertThat(assigneeBRows).hasSize(1);
		assertThat(assigneeCopyBuilder.render(
			assigneeActorB,
			assigneeBRows.get(0),
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(Map.of(
				AssigneeNotificationCopyBuilder.ATTR_CATEGORY_NAME, "Thoát nước",
				AssigneeNotificationCopyBuilder.ATTR_AREA_NAME, "Hòa Phước"
			))
		).body()).contains("Thoát nước", "Hòa Phước");

		// Inject a corrupted row with an unknown "reason" field directly in PostgreSQL:
		// render must isolate the row and return inaccessible generic fallback so sibling rows still render.
		UUID poisonedId = UUID.randomUUID();
		jdbcClient.sql("""
			INSERT INTO notification (id, recipient_id, type, object_id, params, created_at)
			VALUES (:id, :recipientId, 'REPORT_STATUS_CHANGED', :objectId, CAST(:params AS jsonb), :createdAt)
			""")
			.param("id", poisonedId)
			.param("recipientId", residentA)
			.param("objectId", groupRejected)
			.param("params", "{\"reportGroupId\":\"" + groupRejected + "\",\"statusCode\":\"REJECTED\",\"reason\":\"leaked\"}")
			.param("createdAt", OffsetDateTime.ofInstant(readTimestamp, ZoneOffset.UTC))
			.update();
		List<NotificationRowData> residentAWithPoisoned = queryScopedRows(
			NotificationPrefix.RESIDENT.recipientScope(actorA, "n.recipient_id")
		);
		assertThat(residentAWithPoisoned).hasSize(2);
		NotificationRowData poisonedRow = residentAWithPoisoned.stream()
			.filter(r -> r.id().equals(poisonedId))
			.findFirst()
			.orElseThrow();
		NotificationRowData healthyRow = residentAWithPoisoned.stream()
			.filter(r -> !r.id().equals(poisonedId))
			.findFirst()
			.orElseThrow();

		assertThatThrownBy(() -> notificationParamsCodec.deserialize(
			poisonedRow.type(),
			poisonedRow.paramsJson()
		)).isInstanceOf(JacksonException.class);

		NotificationCopy poisonedCopy = residentCopyBuilder.render(
			actorA,
			poisonedRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(Map.of())
		);
		assertThat(poisonedCopy.title()).isEqualTo("Thông báo");
		assertThat(poisonedCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(poisonedCopy.imageUrls()).isEmpty();
		assertThat(poisonedCopy.targetAccessible()).isFalse();

		NotificationCopy healthyCopy = residentCopyBuilder.render(
			actorA,
			healthyRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.hidden(
				Map.of(ResidentNotificationCopyBuilder.ATTR_REJECTION_REASON, "Thiếu thông tin vị trí.")
			)
		);
		assertThat(healthyCopy.body()).contains("Thiếu thông tin vị trí.");
		assertThat(healthyCopy.targetAccessible()).isTrue();
	}

	private List<NotificationRowData> queryScopedRows(ScopePredicate scope) {
		String sql = """
			SELECT n.id, n.recipient_id, n.type, n.object_id, n.params::text AS params_json,
			       n.created_at, n.read_at
			FROM notification n
			WHERE %s
			ORDER BY n.created_at DESC
			""".formatted(scope.sql());
		return scopedJdbcReader.queryList(
			sql,
			scope,
			Map.of(),
			(rs, rowNum) -> new NotificationRowData(
				rs.getObject("id", UUID.class),
				rs.getObject("recipient_id", UUID.class),
				NotificationType.valueOf(rs.getString("type")),
				rs.getObject("object_id", UUID.class),
				rs.getString("params_json"),
				rs.getObject("created_at", OffsetDateTime.class).toInstant(),
				rs.getObject("read_at", OffsetDateTime.class) == null
					? null
					: rs.getObject("read_at", OffsetDateTime.class).toInstant()
			)
		);
	}
}
