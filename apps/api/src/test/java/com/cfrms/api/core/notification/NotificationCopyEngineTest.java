package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.scope.RowScope;
import com.cfrms.api.core.scope.ScopePredicate;
import com.cfrms.api.modules.tracking.AssigneeNotificationCopyBuilder;
import com.cfrms.api.modules.tracking.OfficerNotificationCopyBuilder;
import com.cfrms.api.modules.tracking.ResidentNotificationCopyBuilder;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class NotificationCopyEngineTest {

	private final NotificationParamsCodec codec = new NotificationParamsCodec(JsonMapper.builder().build());

	private List<NotificationCopyEntry<?>> allProductionEntries() {
		List<NotificationCopyEntry<?>> entries = new ArrayList<>();
		entries.addAll(ResidentNotificationCopyBuilder.entries());
		entries.addAll(AssigneeNotificationCopyBuilder.entries());
		entries.addAll(OfficerNotificationCopyBuilder.entries());
		return entries;
	}

	private static AuthenticatedActor actor(UUID userId, Role role, ClientType clientType) {
		return new AuthenticatedActor(userId, role, clientType, UUID.randomUUID());
	}

	@Test
	void productionEntriesPassContractVerifierEvenWhenSystemTestIsUnregistered() {
		List<NotificationCopyEntry<?>> entries = allProductionEntries();
		assertThat(entries).extracting(NotificationCopyEntry::type)
			.containsExactlyInAnyOrder(
				NotificationType.REPORT_STATUS_CHANGED,
				NotificationType.TASK_ASSIGNED,
				NotificationType.TASK_ON_HOLD
			)
			.doesNotContain(NotificationType.SYSTEM_TEST);

		NotificationCopyContractVerifier.verify(entries);

		NotificationCopyEngine engine = new NotificationCopyEngine(codec, entries);
		assertThat(engine.registeredEntriesFor(NotificationPrefix.RESIDENT))
			.extracting(NotificationCopyEntry::type)
			.containsExactly(NotificationType.REPORT_STATUS_CHANGED);
		assertThat(engine.registeredEntriesFor(NotificationPrefix.ASSIGNEE))
			.extracting(NotificationCopyEntry::type)
			.containsExactlyInAnyOrder(NotificationType.TASK_ASSIGNED, NotificationType.TASK_ON_HOLD);
		assertThat(engine.registeredEntriesFor(NotificationPrefix.OFFICER)).isEmpty();
		assertThatThrownBy(() -> engine.registeredEntriesFor(null))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void residentCopyCoversAllFiveStatusesVisibleAndFallbackWithoutLeakingForbiddenFields() {
		NotificationCopyEngine engine = new NotificationCopyEngine(codec, allProductionEntries());
		ResidentNotificationCopyBuilder residentBuilder = new ResidentNotificationCopyBuilder(engine);
		UUID residentId = UUID.randomUUID();
		UUID groupId = UUID.randomUUID();
		AuthenticatedActor resident = actor(residentId, Role.RESIDENT, ClientType.MINI_APP);
		Map<String, String> forbiddenStaffFields = Map.of(
			"assigneeName", "Nguyễn Văn Cán Bộ",
			"unitName", "Phòng KTHTĐT",
			"taskDetails", "Chi tiết nhiệm vụ nội bộ"
		);

		// RECEIVED
		var receivedVisible = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "RECEIVED"),
			NotificationObjectSnapshot.visible(forbiddenStaffFields)
		);
		assertThat(receivedVisible.title()).isEqualTo("Phản ánh đã được tiếp nhận");
		assertThat(receivedVisible.body()).isEqualTo("UBND phường đã tiếp nhận phản ánh của bạn.");
		assertThat(receivedVisible.body()).doesNotContain("Nguyễn Văn Cán Bộ", "Phòng KTHTĐT", "Chi tiết nhiệm vụ nội bộ");
		assertThat(receivedVisible.imageUrls()).isEmpty();
		var receivedFallback = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "RECEIVED"),
			NotificationObjectSnapshot.hidden()
		);
		assertThat(receivedFallback.body()).isEqualTo("Một phản ánh của bạn đã được tiếp nhận.");

		// IN_PROGRESS
		var inProgressVisible = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "IN_PROGRESS"),
			NotificationObjectSnapshot.visible(forbiddenStaffFields)
		);
		assertThat(inProgressVisible.title()).isEqualTo("Phản ánh đã được chuyển sang xử lý");
		assertThat(inProgressVisible.body()).isEqualTo("Phản ánh của bạn đã được chuyển sang xử lý.");
		assertThat(inProgressVisible.body()).doesNotContain("Nguyễn Văn Cán Bộ", "Phòng KTHTĐT");
		var inProgressFallback = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "IN_PROGRESS"),
			NotificationObjectSnapshot.outOfScope()
		);
		assertThat(inProgressFallback.body()).isEqualTo("Một phản ánh của bạn đã được chuyển sang xử lý.");

		// COMPLETED with signed image URLs vs hidden/out-of-scope
		var completedRow = new NotificationRowData(
			UUID.randomUUID(),
			residentId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupId,
			codec.serialize(new NotificationParams.ReportStatusChangedParams(groupId, "COMPLETED")),
			Instant.parse("2026-12-23T01:05:00Z"),
			null
		);
		String signedUrl = "https://demo.example.vn/api/v1/files/after-1?sig=abc";
		NotificationCopy completedVisible = residentBuilder.render(
			resident,
			completedRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(
				forbiddenStaffFields,
				List.of(signedUrl)
			)
		);
		assertThat(completedVisible.title()).isEqualTo("Phản ánh đã hoàn thành xử lý");
		assertThat(completedVisible.body()).doesNotContain("Nguyễn Văn Cán Bộ", "Phòng KTHTĐT");
		assertThat(completedVisible.imageUrls()).containsExactly(signedUrl);

		for (NotificationObjectSnapshot restricted : List.of(
			NotificationObjectSnapshot.hidden(),
			NotificationObjectSnapshot.outOfScope()
		)) {
			NotificationCopy copy = residentBuilder.render(
				resident,
				completedRow,
				(prefix, caller, type, objectId, params) -> restricted
			);
			assertThat(copy.body()).isEqualTo("Một phản ánh của bạn đã hoàn thành xử lý.");
			assertThat(copy.imageUrls()).isEmpty();
			assertThat(copy.targetAccessible()).isEqualTo(restricted instanceof NotificationObjectSnapshot.Hidden);
		}

		// REJECTED with trailing period (no double punctuation), without reason, and drops images.
		var rejectedVisible = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED"),
			NotificationObjectSnapshot.visible(
				Map.of(ResidentNotificationCopyBuilder.ATTR_REJECTION_REASON, "Ảnh mờ không rõ hiện trường."),
				List.of(signedUrl)
			)
		);
		assertThat(rejectedVisible.body())
			.isEqualTo("Phản ánh của bạn đã bị từ chối. Lý do: Ảnh mờ không rõ hiện trường.");
		assertThat(rejectedVisible.imageUrls()).isEmpty();
		assertThat(rejectedVisible.targetAccessible()).isTrue();

		// AD-15 rule 2 & Story 9.4: REJECTED has hiddenAt set immediately on rejection,
		// so Hidden snapshot with allowed rejectionReason MUST still render the reason without images.
		var rejectedHiddenWithReason = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED"),
			NotificationObjectSnapshot.hidden(
				Map.of(ResidentNotificationCopyBuilder.ATTR_REJECTION_REASON, "Ảnh mờ không rõ hiện trường.")
			)
		);
		assertThat(rejectedHiddenWithReason.title()).isEqualTo("Phản ánh bị từ chối");
		assertThat(rejectedHiddenWithReason.body())
			.isEqualTo("Phản ánh của bạn đã bị từ chối. Lý do: Ảnh mờ không rõ hiện trường.");
		assertThat(rejectedHiddenWithReason.imageUrls()).isEmpty();
		assertThat(rejectedHiddenWithReason.targetAccessible()).isTrue();

		var rejectedHiddenEmpty = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED"),
			NotificationObjectSnapshot.hidden()
		);
		assertThat(rejectedHiddenEmpty.body()).isEqualTo("Phản ánh của bạn đã bị từ chối.");
		assertThat(rejectedHiddenEmpty.imageUrls()).isEmpty();
		assertThat(rejectedHiddenEmpty.targetAccessible()).isTrue();

		var rejectedOutOfScope = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED"),
			NotificationObjectSnapshot.outOfScope()
		);
		assertThat(rejectedOutOfScope.body()).isEqualTo("Một phản ánh của bạn đã có kết quả từ chối.");
		assertThat(rejectedOutOfScope.imageUrls()).isEmpty();
		assertThat(rejectedOutOfScope.targetAccessible()).isFalse();

		var rejectedNoReason = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED"),
			NotificationObjectSnapshot.visible(Map.of())
		);
		assertThat(rejectedNoReason.body()).isEqualTo("Phản ánh của bạn đã bị từ chối.");

		// CLOSED with note (no double punctuation), without note, and fallback.
		var closedWithNote = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "CLOSED"),
			NotificationObjectSnapshot.visible(Map.of(
				ResidentNotificationCopyBuilder.ATTR_CLOSURE_NOTE, "Thuộc tuyến đường cấp thành phố."
			))
		);
		assertThat(closedWithNote.body())
			.isEqualTo("Ngoài thẩm quyền của phường. Ghi chú: Thuộc tuyến đường cấp thành phố. Vui lòng liên hệ tổng đài 1022 của thành phố để được hỗ trợ.");

		var closedNoNote = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "CLOSED"),
			NotificationObjectSnapshot.visible(Map.of())
		);
		assertThat(closedNoNote.body())
			.isEqualTo("Ngoài thẩm quyền của phường. Vui lòng liên hệ tổng đài 1022 của thành phố để được hỗ trợ.");

		var closedFallback = residentBuilder.renderForSnapshot(
			new NotificationParams.ReportStatusChangedParams(groupId, "CLOSED"),
			NotificationObjectSnapshot.hidden()
		);
		assertThat(closedFallback.body()).isEqualTo("Một phản ánh của bạn đã được đóng.");

		// Unregistered SYSTEM_TEST returns generic fallback safely without throwing.
		var systemTestRow = new NotificationRowData(
			UUID.randomUUID(),
			residentId,
			NotificationType.SYSTEM_TEST,
			UUID.randomUUID(),
			codec.serialize(new NotificationParams.SystemTestParams("PING")),
			Instant.parse("2026-12-23T01:10:00Z"),
			null
		);
		NotificationCopy systemTestCopy = residentBuilder.render(
			resident,
			systemTestRow,
			(prefix, caller, type, objectId, params) -> NotificationObjectSnapshot.visible(
				Map.of("secret", "must-not-appear"),
				List.of("https://demo.example.vn/api/v1/files/secret")
			)
		);
		assertThat(systemTestCopy.title()).isEqualTo("Thông báo");
		assertThat(systemTestCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(systemTestCopy.imageUrls()).isEmpty();
		assertThat(systemTestCopy.targetAccessible()).isFalse();
	}

	@Test
	void assigneeCopyCoversAllAttributeBranchesAndOnHoldSafetyMessage() {
		assertThat(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE)
			.isEqualTo(NotificationType.TASK_ON_HOLD.defaultPushTitle());

		NotificationCopyEngine engine = new NotificationCopyEngine(codec, allProductionEntries());
		AssigneeNotificationCopyBuilder assigneeBuilder = new AssigneeNotificationCopyBuilder(engine);
		UUID taskId = UUID.randomUUID();
		var assignedParams = new NotificationParams.TaskAssignedParams(taskId);
		var onHoldParams = new NotificationParams.TaskOnHoldParams(taskId);

		assertThat(assigneeBuilder.renderForSnapshot(
			assignedParams,
			NotificationObjectSnapshot.visible(Map.of(
				AssigneeNotificationCopyBuilder.ATTR_CATEGORY_NAME, "Rác thải sinh hoạt",
				AssigneeNotificationCopyBuilder.ATTR_AREA_NAME, "Hòa Xuân."
			))
		).body()).isEqualTo("Bạn được giao một nhiệm vụ mới (Rác thải sinh hoạt, khu vực Hòa Xuân).");

		assertThat(assigneeBuilder.renderForSnapshot(
			assignedParams,
			NotificationObjectSnapshot.visible(Map.of(
				AssigneeNotificationCopyBuilder.ATTR_CATEGORY_NAME, "Rác thải sinh hoạt"
			))
		).body()).isEqualTo("Bạn được giao một nhiệm vụ mới (Rác thải sinh hoạt).");

		assertThat(assigneeBuilder.renderForSnapshot(
			assignedParams,
			NotificationObjectSnapshot.visible(Map.of(
				AssigneeNotificationCopyBuilder.ATTR_AREA_NAME, "Hòa Xuân."
			))
		).body()).isEqualTo("Bạn được giao một nhiệm vụ mới tại khu vực Hòa Xuân.");

		assertThat(assigneeBuilder.renderForSnapshot(
			assignedParams,
			NotificationObjectSnapshot.visible(Map.of())
		).body()).isEqualTo("Bạn được giao một nhiệm vụ mới. Mở chi tiết nhiệm vụ để xem thông tin.");

		assertThat(assigneeBuilder.renderForSnapshot(assignedParams, NotificationObjectSnapshot.hidden()).body())
			.isEqualTo("Bạn có một thông báo về nhiệm vụ được giao.");
		assertThat(assigneeBuilder.renderForSnapshot(assignedParams, NotificationObjectSnapshot.outOfScope()).body())
			.isEqualTo("Bạn có một thông báo về nhiệm vụ được giao.");

		// TASK_ON_HOLD visible with/without area (drops images), hidden, and out-of-scope.
		NotificationCopy onHoldWithArea = assigneeBuilder.renderForSnapshot(
			onHoldParams,
			NotificationObjectSnapshot.visible(
				Map.of(AssigneeNotificationCopyBuilder.ATTR_AREA_NAME, "Hòa Châu."),
				List.of("https://demo.example.vn/api/v1/files/hazard")
			)
		);
		assertThat(onHoldWithArea.title()).isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
		assertThat(onHoldWithArea.body()).isEqualTo(
			AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE + ". Nhiệm vụ tại khu vực Hòa Châu đã được tạm dừng."
		);
		assertThat(onHoldWithArea.imageUrls()).isEmpty();

		assertThat(assigneeBuilder.renderForSnapshot(onHoldParams, NotificationObjectSnapshot.visible(Map.of())).body())
			.isEqualTo(
				AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE
					+ ". Nhiệm vụ của bạn đã được tạm dừng chờ xác minh."
			);
		assertThat(assigneeBuilder.renderForSnapshot(onHoldParams, NotificationObjectSnapshot.hidden()).body())
			.isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE + ".");
		assertThat(assigneeBuilder.renderForSnapshot(onHoldParams, NotificationObjectSnapshot.outOfScope()).title())
			.isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
	}

	@Test
	void officerBuilderAndRoleMatrixEnforceStrictPrefixAndGenericFallbackOnMismatch() {
		NotificationCopyEngine engine = new NotificationCopyEngine(codec, allProductionEntries());
		OfficerNotificationCopyBuilder officerBuilder = new OfficerNotificationCopyBuilder(engine);
		ResidentNotificationCopyBuilder residentBuilder = new ResidentNotificationCopyBuilder(engine);
		AssigneeNotificationCopyBuilder assigneeBuilder = new AssigneeNotificationCopyBuilder(engine);

		UUID officerId = UUID.randomUUID();
		UUID groupId = UUID.randomUUID();
		AuthenticatedActor officer = actor(officerId, Role.WARD_OFFICER, ClientType.WEB);
		AuthenticatedActor leader = actor(UUID.randomUUID(), Role.WARD_LEADER, ClientType.WEB);
		AuthenticatedActor admin = actor(UUID.randomUUID(), Role.ADMIN, ClientType.WEB);
		AuthenticatedActor resident = actor(UUID.randomUUID(), Role.RESIDENT, ClientType.MINI_APP);
		AuthenticatedActor assignee = actor(UUID.randomUUID(), Role.TASK_ASSIGNEE, ClientType.MOBILE);

		var residentRow = new NotificationRowData(
			UUID.randomUUID(),
			officerId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupId,
			codec.serialize(new NotificationParams.ReportStatusChangedParams(groupId, "REJECTED")),
			Instant.parse("2026-12-23T03:00:00Z"),
			null
		);

		// Cross-prefix row returns generic fallback (never citizen wording or status leak) without calling resolver.
		AtomicBoolean resolverCalled = new AtomicBoolean(false);
		NotificationCopy mismatchCopy = officerBuilder.render(
			officer,
			residentRow,
			(prefix, caller, type, objectId, params) -> {
				resolverCalled.set(true);
				return NotificationObjectSnapshot.visible(Map.of("leak", "forbidden"));
			}
		);
		assertThat(resolverCalled.get()).isFalse();
		assertThat(mismatchCopy.title()).isEqualTo("Thông báo");
		assertThat(mismatchCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(mismatchCopy.imageUrls()).isEmpty();
		assertThat(mismatchCopy.targetAccessible()).isFalse();

		// renderForSnapshot on officer builder also returns generic fallback for foreign/unregistered types.
		NotificationCopy officerSnapshotMismatch = officerBuilder.renderForSnapshot(
			new NotificationParams.TaskOnHoldParams(UUID.randomUUID()),
			NotificationObjectSnapshot.visible(Map.of("x", "y"))
		);
		assertThat(officerSnapshotMismatch.title()).isEqualTo("Thông báo");
		assertThat(officerSnapshotMismatch.body()).isEqualTo("Bạn có một thông báo mới.");

		// Full cross-role & unauthenticated matrix.
		NotificationObjectResolver unused = (p, a, t, id, params) -> NotificationObjectSnapshot.hidden();
		for (NotificationPrefix prefix : NotificationPrefix.values()) {
			assertThatThrownBy(() -> prefix.assertMatches(null))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
			assertThatThrownBy(() -> prefix.recipientScope(null, "n.recipient_id"))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
			assertThatThrownBy(() -> prefix.assertMatches(actor(null, prefix.role(), ClientType.WEB)))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
		}
		assertThat(NotificationPrefix.RESIDENT.path()).isEqualTo("/resident");
		assertThat(NotificationPrefix.ASSIGNEE.path()).isEqualTo("/assignee");
		assertThat(NotificationPrefix.OFFICER.path()).isEqualTo("/officer");

		ScopePredicate scope = NotificationPrefix.RESIDENT.recipientScope(resident, "n.recipient_id");
		assertThat(scope.sql()).isEqualTo("n.recipient_id = :" + RowScope.ACTOR_ID_PARAM);
		assertThat(scope.params()).isEqualTo(Map.of(RowScope.ACTOR_ID_PARAM, resident.userId()));

		for (AuthenticatedActor forbidden : List.of(admin, leader, resident, assignee)) {
			assertThatThrownBy(() -> officerBuilder.render(forbidden, residentRow, unused))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.FORBIDDEN);
		}
		for (AuthenticatedActor forbidden : List.of(admin, leader, officer, assignee)) {
			assertThatThrownBy(() -> residentBuilder.render(forbidden, residentRow, unused))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.FORBIDDEN);
		}
		for (AuthenticatedActor forbidden : List.of(admin, leader, officer, resident)) {
			assertThatThrownBy(() -> assigneeBuilder.render(forbidden, residentRow, unused))
				.isInstanceOf(BusinessException.class)
				.extracting(ex -> ((BusinessException) ex).getCode())
				.isEqualTo(ApiErrorCode.FORBIDDEN);
		}
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { " ", "recipient_id; DROP TABLE notification", "1col", "n.recipient-id", "n..id", "n.", "a.b.c" })
	void recipientScopeRejectsInvalidSqlColumnIdentifiers(String badColumn) {
		AuthenticatedActor resident = actor(UUID.randomUUID(), Role.RESIDENT, ClientType.MINI_APP);
		assertThatThrownBy(() -> NotificationPrefix.RESIDENT.recipientScope(resident, badColumn))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Invalid SQL column identifier");
	}

	@Test
	void engineHandlesForeignCorruptRowsObjectIdMismatchNullSnapshotAndBrokenEntriesSafely() {
		UUID ownerId = UUID.randomUUID();
		UUID otherResidentId = UUID.randomUUID();
		UUID groupA = UUID.randomUUID();
		UUID groupB = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();
		AuthenticatedActor owner = actor(ownerId, Role.RESIDENT, ClientType.MINI_APP);
		AuthenticatedActor otherResident = actor(otherResidentId, Role.RESIDENT, ClientType.MINI_APP);
		AuthenticatedActor assignee = actor(ownerId, Role.TASK_ASSIGNEE, ClientType.MOBILE);

		NotificationCopyEngine engine = new NotificationCopyEngine(codec, allProductionEntries());
		AtomicBoolean resolverCalled = new AtomicBoolean(false);
		NotificationObjectResolver spyingResolver = (prefix, caller, type, objectId, params) -> {
			resolverCalled.set(true);
			return NotificationObjectSnapshot.visible(Map.of(), List.of("https://leak.example/img"));
		};

		// Foreign recipient with CORRUPT JSON must return generic fallback without throwing or calling resolver.
		var corruptForeignRow = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupA,
			"{\"broken\":true,\"reason\":\"secret\"}",
			Instant.parse("2026-12-23T04:00:00Z"),
			null
		);
		NotificationCopy foreignCopy = engine.render(
			NotificationPrefix.RESIDENT,
			otherResident,
			corruptForeignRow,
			spyingResolver
		);
		assertThat(resolverCalled.get()).isFalse();
		assertThat(foreignCopy.title()).isEqualTo("Thông báo");
		assertThat(foreignCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(foreignCopy.imageUrls()).isEmpty();

		// Same owner, corrupt JSON is isolated per row and returns inaccessible generic fallback.
		// Direct codec.deserialize still fails closed with JacksonException.
		assertThatThrownBy(() -> codec.deserialize(
			NotificationType.REPORT_STATUS_CHANGED,
			corruptForeignRow.paramsJson()
		)).isInstanceOf(JacksonException.class);
		NotificationCopy corruptOwnCopy = engine.render(
			NotificationPrefix.RESIDENT,
			owner,
			corruptForeignRow,
			spyingResolver
		);
		assertThat(resolverCalled.get()).isFalse();
		assertThat(corruptOwnCopy.title()).isEqualTo("Thông báo");
		assertThat(corruptOwnCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(corruptOwnCopy.imageUrls()).isEmpty();
		assertThat(corruptOwnCopy.targetAccessible()).isFalse();

		// Resolver throwing RuntimeException on valid params uses entry renderFallback with targetAccessible=false.
		var validRowForResolverErr = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupA,
			codec.serialize(new NotificationParams.ReportStatusChangedParams(groupA, "RECEIVED")),
			Instant.parse("2026-12-23T04:02:00Z"),
			null
		);
		NotificationCopy resolverErrCopy = engine.render(
			NotificationPrefix.RESIDENT,
			owner,
			validRowForResolverErr,
			(p, c, t, id, params) -> {
				throw new IllegalStateException("resolver down");
			}
		);
		assertThat(resolverErrCopy.title()).isEqualTo("Cập nhật trạng thái phản ánh");
		assertThat(resolverErrCopy.body()).isEqualTo("Một phản ánh của bạn đã được tiếp nhận.");
		assertThat(resolverErrCopy.imageUrls()).isEmpty();
		assertThat(resolverErrCopy.targetAccessible()).isFalse();

		// TASK_ON_HOLD preserves safety copy when resolver fails so assignees never lose the urgent warning.
		var onHoldRow = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.TASK_ON_HOLD,
			taskId,
			codec.serialize(new NotificationParams.TaskOnHoldParams(taskId)),
			Instant.parse("2026-12-23T04:03:00Z"),
			null
		);
		NotificationCopy onHoldResolverErrCopy = engine.render(
			NotificationPrefix.ASSIGNEE,
			assignee,
			onHoldRow,
			(p, c, t, id, params) -> {
				throw new IllegalStateException("resolver down");
			}
		);
		assertThat(onHoldResolverErrCopy.title())
			.isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
		assertThat(onHoldResolverErrCopy.body())
			.contains(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
		assertThat(onHoldResolverErrCopy.imageUrls()).isEmpty();
		assertThat(onHoldResolverErrCopy.targetAccessible()).isFalse();

		// Mismatched row.objectId vs params.reportGroupId falls back without invoking resolver.
		var mismatchedObjectRow = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupA,
			codec.serialize(new NotificationParams.ReportStatusChangedParams(groupB, "REJECTED")),
			Instant.parse("2026-12-23T04:05:00Z"),
			null
		);
		NotificationCopy mismatchCopy = engine.render(
			NotificationPrefix.RESIDENT,
			owner,
			mismatchedObjectRow,
			spyingResolver
		);
		assertThat(resolverCalled.get()).isFalse();
		assertThat(mismatchCopy.title()).isEqualTo("Thông báo");
		assertThat(mismatchCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(mismatchCopy.targetAccessible()).isFalse();

		// Resolver returning null snapshot falls back cleanly and marks inaccessible.
		var validRow = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.REPORT_STATUS_CHANGED,
			groupA,
			codec.serialize(new NotificationParams.ReportStatusChangedParams(groupA, "RECEIVED")),
			Instant.parse("2026-12-23T04:10:00Z"),
			null
		);
		NotificationCopy nullSnapshotCopy = engine.render(
			NotificationPrefix.RESIDENT,
			owner,
			validRow,
			(p, c, t, id, params) -> null
		);
		assertThat(nullSnapshotCopy.body()).isEqualTo("Một phản ánh của bạn đã được tiếp nhận.");
		assertThat(nullSnapshotCopy.imageUrls()).isEmpty();
		assertThat(nullSnapshotCopy.targetAccessible()).isFalse();

		// Runtime image stripping on leaking fallback (Hidden keeps accessible=true, OutOfScope sets accessible=false).
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> leakingFallback =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Nhiệm vụ mới", "OK"),
				p -> new NotificationCopy("Fallback", "Text", List.of("https://leak.example/secret")),
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		var taskRow = new NotificationRowData(
			UUID.randomUUID(),
			ownerId,
			NotificationType.TASK_ASSIGNED,
			taskId,
			codec.serialize(new NotificationParams.TaskAssignedParams(taskId)),
			Instant.parse("2026-12-23T04:15:00Z"),
			null
		);
		NotificationCopy strippedHidden = new NotificationCopyEngine(codec, List.of(leakingFallback))
			.render(NotificationPrefix.ASSIGNEE, assignee, taskRow, (p, c, t, id, params) -> NotificationObjectSnapshot.hidden());
		assertThat(strippedHidden.title()).isEqualTo("Fallback");
		assertThat(strippedHidden.imageUrls()).isEmpty();
		assertThat(strippedHidden.targetAccessible()).isTrue();

		NotificationCopy strippedOutOfScope = new NotificationCopyEngine(codec, List.of(leakingFallback))
			.render(NotificationPrefix.ASSIGNEE, assignee, taskRow, (p, c, t, id, params) -> NotificationObjectSnapshot.outOfScope());
		assertThat(strippedOutOfScope.title()).isEqualTo("Fallback");
		assertThat(strippedOutOfScope.imageUrls()).isEmpty();
		assertThat(strippedOutOfScope.targetAccessible()).isFalse();

		// renderFallback returning null -> inaccessible genericFallback.
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> nullFallback =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Nhiệm vụ mới", "OK"),
				p -> null,
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		NotificationCopy fromNullFallback = new NotificationCopyEngine(codec, List.of(nullFallback))
			.render(NotificationPrefix.ASSIGNEE, assignee, taskRow, (p, c, t, id, params) -> NotificationObjectSnapshot.outOfScope());
		assertThat(fromNullFallback.title()).isEqualTo("Thông báo");
		assertThat(fromNullFallback.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(fromNullFallback.targetAccessible()).isFalse();

		// renderFallback throwing -> inaccessible genericFallback.
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> throwingFallback =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Nhiệm vụ mới", "OK"),
				p -> {
					throw new IllegalStateException("boom");
				},
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		NotificationCopy fromThrowingFallback = new NotificationCopyEngine(codec, List.of(throwingFallback))
			.render(NotificationPrefix.ASSIGNEE, assignee, taskRow, (p, c, t, id, params) -> NotificationObjectSnapshot.hidden());
		assertThat(fromThrowingFallback.title()).isEqualTo("Thông báo");
		assertThat(fromThrowingFallback.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(fromThrowingFallback.targetAccessible()).isFalse();

		// renderVisible returning null or throwing falls back to entry renderFallback with targetAccessible=false.
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> nullVisible =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> null,
				p -> NotificationCopy.textOnly("Fallback", "OK"),
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		NotificationCopy fromNullVisible = new NotificationCopyEngine(codec, List.of(nullVisible))
			.render(
				NotificationPrefix.ASSIGNEE,
				assignee,
				taskRow,
				(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
			);
		assertThat(fromNullVisible.title()).isEqualTo("Fallback");
		assertThat(fromNullVisible.body()).isEqualTo("OK");
		assertThat(fromNullVisible.targetAccessible()).isFalse();

		NotificationCopyEntry<NotificationParams.TaskAssignedParams> throwingVisible =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> {
					throw new IllegalStateException("visible boom");
				},
				p -> NotificationCopy.textOnly("Fallback", "OK"),
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		NotificationCopy fromThrowingVisible = new NotificationCopyEngine(codec, List.of(throwingVisible))
			.render(
				NotificationPrefix.ASSIGNEE,
				assignee,
				taskRow,
				(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
			);
		assertThat(fromThrowingVisible.title()).isEqualTo("Fallback");
		assertThat(fromThrowingVisible.body()).isEqualTo("OK");
		assertThat(fromThrowingVisible.targetAccessible()).isFalse();

		// renderHidden throwing or returning null falls back to entry renderFallback with targetAccessible=false.
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> badHiddenEntry =
			new NotificationCopyEntry<>() {
				@Override
				public NotificationType type() {
					return NotificationType.TASK_ASSIGNED;
				}

				@Override
				public NotificationPrefix prefix() {
					return NotificationPrefix.ASSIGNEE;
				}

				@Override
				public NotificationCopy renderVisible(
					NotificationParams.TaskAssignedParams params,
					NotificationObjectSnapshot.Visible snapshot
				) {
					return NotificationCopy.textOnly("Nhiệm vụ mới", "OK");
				}

				@Override
				public NotificationCopy renderHidden(
					NotificationParams.TaskAssignedParams params,
					NotificationObjectSnapshot.Hidden snapshot
				) {
					if (snapshot.attribute("throw") != null) {
						throw new IllegalStateException("hidden boom");
					}
					return null;
				}

				@Override
				public NotificationCopy renderFallback(NotificationParams.TaskAssignedParams params) {
					return NotificationCopy.textOnly("Fallback", "OK");
				}

				@Override
				public List<NotificationParams.TaskAssignedParams> sampleParams() {
					return List.of(new NotificationParams.TaskAssignedParams(taskId));
				}
			};
		NotificationCopyEngine badHiddenEngine = new NotificationCopyEngine(codec, List.of(badHiddenEntry));
		NotificationCopy hiddenThrowCopy = badHiddenEngine.render(
			NotificationPrefix.ASSIGNEE,
			assignee,
			taskRow,
			(p, c, t, id, params) -> NotificationObjectSnapshot.hidden(Map.of("throw", "1"))
		);
		assertThat(hiddenThrowCopy.title()).isEqualTo("Fallback");
		assertThat(hiddenThrowCopy.body()).isEqualTo("OK");
		assertThat(hiddenThrowCopy.targetAccessible()).isFalse();

		NotificationCopy hiddenNullCopy = badHiddenEngine.render(
			NotificationPrefix.ASSIGNEE,
			assignee,
			taskRow,
			(p, c, t, id, params) -> NotificationObjectSnapshot.hidden()
		);
		assertThat(hiddenNullCopy.title()).isEqualTo("Fallback");
		assertThat(hiddenNullCopy.body()).isEqualTo("OK");
		assertThat(hiddenNullCopy.targetAccessible()).isFalse();

		// When renderVisible/renderHidden AND renderFallback both fail, degrades to genericFallback.
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> doubleFailVisible =
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> {
					throw new IllegalStateException("visible boom");
				},
				p -> {
					throw new IllegalStateException("fallback boom");
				},
				List.of(new NotificationParams.TaskAssignedParams(taskId))
			);
		NotificationCopy doubleFailCopy = new NotificationCopyEngine(codec, List.of(doubleFailVisible))
			.render(
				NotificationPrefix.ASSIGNEE,
				assignee,
				taskRow,
				(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
			);
		assertThat(doubleFailCopy.title()).isEqualTo("Thông báo");
		assertThat(doubleFailCopy.body()).isEqualTo("Bạn có một thông báo mới.");
		assertThat(doubleFailCopy.targetAccessible()).isFalse();

		// TASK_ON_HOLD renderVisible/renderHidden failure still preserves safety copy.
		NotificationCopyEntry<NotificationParams.TaskOnHoldParams> onHoldBadRenderers =
			new NotificationCopyEntry<>() {
				@Override
				public NotificationType type() {
					return NotificationType.TASK_ON_HOLD;
				}

				@Override
				public NotificationPrefix prefix() {
					return NotificationPrefix.ASSIGNEE;
				}

				@Override
				public NotificationCopy renderVisible(
					NotificationParams.TaskOnHoldParams params,
					NotificationObjectSnapshot.Visible snapshot
				) {
					throw new IllegalStateException("visible boom");
				}

				@Override
				public NotificationCopy renderHidden(
					NotificationParams.TaskOnHoldParams params,
					NotificationObjectSnapshot.Hidden snapshot
				) {
					return null;
				}

				@Override
				public NotificationCopy renderFallback(NotificationParams.TaskOnHoldParams params) {
					return NotificationCopy.textOnly(
						AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE,
						AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE + "."
					);
				}

				@Override
				public List<NotificationParams.TaskOnHoldParams> sampleParams() {
					return List.of(new NotificationParams.TaskOnHoldParams(taskId));
				}
			};
		NotificationCopyEngine onHoldBadEngine = new NotificationCopyEngine(codec, List.of(onHoldBadRenderers));
		NotificationCopy onHoldVisibleFail = onHoldBadEngine.render(
			NotificationPrefix.ASSIGNEE,
			assignee,
			onHoldRow,
			(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
		);
		assertThat(onHoldVisibleFail.title())
			.isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
		assertThat(onHoldVisibleFail.targetAccessible()).isFalse();

		NotificationCopy onHoldHiddenFail = onHoldBadEngine.render(
			NotificationPrefix.ASSIGNEE,
			assignee,
			onHoldRow,
			(p, c, t, id, params) -> NotificationObjectSnapshot.hidden()
		);
		assertThat(onHoldHiddenFail.title())
			.isEqualTo(AssigneeNotificationCopyBuilder.TASK_ON_HOLD_SAFETY_MESSAGE);
		assertThat(onHoldHiddenFail.targetAccessible()).isFalse();

		// Duplicate registration fails in engine constructor.
		assertThatThrownBy(() -> new NotificationCopyEngine(codec, List.of(leakingFallback, leakingFallback)))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Duplicate NotificationCopyEntry");
	}

	@Test
	void warningLogsNeverIncludeExceptionMessagesThrowableOrRawParams() {
		Logger logger = (Logger) LoggerFactory.getLogger(NotificationCopyEngine.class);
		ListAppender<ILoggingEvent> appender = new ListAppender<>();
		appender.start();
		logger.addAppender(appender);
		try {
			UUID ownerId = UUID.randomUUID();
			UUID groupId = UUID.randomUUID();
			UUID taskId = UUID.randomUUID();
			AuthenticatedActor resident = actor(ownerId, Role.RESIDENT, ClientType.MINI_APP);
			AuthenticatedActor assignee = actor(ownerId, Role.TASK_ASSIGNEE, ClientType.MOBILE);

			NotificationCopyEngine engine = new NotificationCopyEngine(codec, allProductionEntries());

			// 1. Decode failure: bad statusCode, bad UUID, unknown prose key.
			List<String> poisonedPayloads = List.of(
				"{\"reportGroupId\":\"" + groupId + "\",\"statusCode\":\"SECRET_STATUS_LEAK\"}",
				"{\"reportGroupId\":\"SECRET_UUID_LEAK\",\"statusCode\":\"REJECTED\"}",
				"{\"reportGroupId\":\"" + groupId + "\",\"statusCode\":\"REJECTED\",\"reason\":\"SECRET_PROSE_LEAK\"}"
			);
			for (String payload : poisonedPayloads) {
				var row = new NotificationRowData(
					UUID.randomUUID(),
					ownerId,
					NotificationType.REPORT_STATUS_CHANGED,
					groupId,
					payload,
					Instant.parse("2026-12-23T05:00:00Z"),
					null
				);
				assertThat(engine.render(
					NotificationPrefix.RESIDENT,
					resident,
					row,
					(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
				).targetAccessible()).isFalse();
			}

			// 2. Resolver failure with sensitive exception message.
			var validResidentRow = new NotificationRowData(
				UUID.randomUUID(),
				ownerId,
				NotificationType.REPORT_STATUS_CHANGED,
				groupId,
				codec.serialize(new NotificationParams.ReportStatusChangedParams(groupId, "RECEIVED")),
				Instant.parse("2026-12-23T05:01:00Z"),
				null
			);
			engine.render(
				NotificationPrefix.RESIDENT,
				resident,
				validResidentRow,
				(p, c, t, id, params) -> {
					throw new IllegalStateException("SECRET_RESOLVER_MSG");
				}
			);

			// 3. renderVisible, renderHidden, and renderFallback failures with sensitive messages.
			NotificationCopyEntry<NotificationParams.TaskAssignedParams> noisyEntry =
				new NotificationCopyEntry<>() {
					@Override
					public NotificationType type() {
						return NotificationType.TASK_ASSIGNED;
					}

					@Override
					public NotificationPrefix prefix() {
						return NotificationPrefix.ASSIGNEE;
					}

					@Override
					public NotificationCopy renderVisible(
						NotificationParams.TaskAssignedParams params,
						NotificationObjectSnapshot.Visible snapshot
					) {
						throw new IllegalStateException("SECRET_VISIBLE_MSG");
					}

					@Override
					public NotificationCopy renderHidden(
						NotificationParams.TaskAssignedParams params,
						NotificationObjectSnapshot.Hidden snapshot
					) {
						throw new IllegalStateException("SECRET_HIDDEN_MSG");
					}

					@Override
					public NotificationCopy renderFallback(NotificationParams.TaskAssignedParams params) {
						throw new IllegalStateException("SECRET_FALLBACK_MSG");
					}

					@Override
					public List<NotificationParams.TaskAssignedParams> sampleParams() {
						return List.of(new NotificationParams.TaskAssignedParams(taskId));
					}
				};
			NotificationCopyEngine noisyEngine = new NotificationCopyEngine(codec, List.of(noisyEntry));
			var taskRow = new NotificationRowData(
				UUID.randomUUID(),
				ownerId,
				NotificationType.TASK_ASSIGNED,
				taskId,
				codec.serialize(new NotificationParams.TaskAssignedParams(taskId)),
				Instant.parse("2026-12-23T05:02:00Z"),
				null
			);
			noisyEngine.render(
				NotificationPrefix.ASSIGNEE,
				assignee,
				taskRow,
				(p, c, t, id, params) -> NotificationObjectSnapshot.visible(Map.of())
			);
			noisyEngine.render(
				NotificationPrefix.ASSIGNEE,
				assignee,
				taskRow,
				(p, c, t, id, params) -> NotificationObjectSnapshot.hidden()
			);

			List<ILoggingEvent> warnings = appender.list.stream()
				.filter(event -> event.getLevel().equals(Level.WARN))
				.toList();
			assertThat(warnings).hasSizeGreaterThanOrEqualTo(7);

			for (ILoggingEvent warning : warnings) {
				assertThat(warning.getThrowableProxy())
					.as("Warning log must not attach throwable stacktrace/message: %s", warning.getFormattedMessage())
					.isNull();
				assertThat(warning.getFormattedMessage())
					.contains("exceptionType=")
					.doesNotContain(
						"SECRET_STATUS_LEAK",
						"SECRET_UUID_LEAK",
						"SECRET_PROSE_LEAK",
						"SECRET_RESOLVER_MSG",
						"SECRET_VISIBLE_MSG",
						"SECRET_HIDDEN_MSG",
						"SECRET_FALLBACK_MSG"
					);
			}
		}
		finally {
			logger.detachAppender(appender);
			appender.stop();
		}
	}

	@Test
	void contractVerifierChecksEveryFailureBranchAndAggregatesViolations() {
		UUID sampleTaskId = UUID.randomUUID();
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> validTaskEntry =
			AssigneeNotificationCopyBuilder.entries().stream()
				.filter(e -> e.type() == NotificationType.TASK_ASSIGNED)
				.map(e -> {
					@SuppressWarnings("unchecked")
					var typed = (NotificationCopyEntry<NotificationParams.TaskAssignedParams>) e;
					return typed;
				})
				.findFirst()
				.orElseThrow();

		// Empty list and null guards
		NotificationCopyContractVerifier.verify(List.of());
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(), null))
			.isInstanceOf(NullPointerException.class);

		// Null element, null type, null prefix
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(Arrays.asList((NotificationCopyEntry<?>) null)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Registered entry must not be null");
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(null, NotificationPrefix.ASSIGNEE, (p, s) -> null, p -> null, List.of())
		)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Entry type must not be null");
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				null,
				(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				p -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				List.of(new NotificationParams.TaskAssignedParams(sampleTaskId))
			)
		)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("does not match type prefix");

		// Missing assignee push title (blank and null)
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(
			List.of(validTaskEntry),
			type -> "   "
		)).isInstanceOf(IllegalStateException.class).hasMessageContaining("defaultPushTitle");
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(
			List.of(validTaskEntry),
			type -> null
		)).isInstanceOf(IllegalStateException.class).hasMessageContaining("defaultPushTitle");

		// Null / empty sampleParams / null sample element / mismatched sample type
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				p -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				null
			)
		))).isInstanceOf(IllegalStateException.class).hasMessageContaining("sampleParams must contain at least one sample");
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				p -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				List.of()
			)
		))).isInstanceOf(IllegalStateException.class).hasMessageContaining("sampleParams must contain at least one sample");
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				p -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				Arrays.asList((NotificationParams.TaskAssignedParams) null)
			)
		))).isInstanceOf(IllegalStateException.class).hasMessageContaining("sample param must not be null");

		// Fallback returning image URL, null visible, null fallback, throwing visible/fallback
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
				p -> new NotificationCopy("Tiêu đề", "Fallback", List.of("https://demo.example.vn/api/v1/files/leaked")),
				List.of(new NotificationParams.TaskAssignedParams(sampleTaskId))
			)
		))).isInstanceOf(IllegalStateException.class).hasMessageContaining("must not include imageUrls");

		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> {
					throw new RuntimeException("visible boom");
				},
				p -> {
					throw new RuntimeException("fallback boom");
				},
				List.of(new NotificationParams.TaskAssignedParams(sampleTaskId))
			)
		)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("renderVisible threw exception")
			.hasMessageContaining("renderFallback threw exception");

		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(
			entry(
				NotificationType.TASK_ASSIGNED,
				NotificationPrefix.ASSIGNEE,
				(p, s) -> null,
				p -> null,
				List.of(new NotificationParams.TaskAssignedParams(sampleTaskId))
			)
		)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("visible-empty")
			.hasMessageContaining("fallback");

		// Populated visible snapshot null element and blank title
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> badPopulated =
			new NotificationCopyEntry<>() {
				@Override
				public NotificationType type() {
					return NotificationType.TASK_ASSIGNED;
				}

				@Override
				public NotificationPrefix prefix() {
					return NotificationPrefix.ASSIGNEE;
				}

				@Override
				public NotificationCopy renderVisible(
					NotificationParams.TaskAssignedParams params,
					NotificationObjectSnapshot.Visible snapshot
				) {
					return snapshot.attribute("trigger") != null
						? NotificationCopy.textOnly(" ", "bad")
						: NotificationCopy.textOnly("Tiêu đề", "Nội dung");
				}

				@Override
				public NotificationCopy renderFallback(NotificationParams.TaskAssignedParams params) {
					return NotificationCopy.textOnly("Tiêu đề", "Fallback");
				}

				@Override
				public List<NotificationParams.TaskAssignedParams> sampleParams() {
					return List.of(new NotificationParams.TaskAssignedParams(sampleTaskId));
				}

				@Override
				public List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
					return Arrays.asList(null, NotificationObjectSnapshot.visible(Map.of("trigger", "1")));
				}
			};
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(badPopulated)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("sampleVisibleSnapshots must not contain null entries")
			.hasMessageContaining("populated snapshot");

		// Failing renderHidden (null sampleHiddenSnapshots entry, throwing, null, image leak)
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> badHiddenVerifierEntry =
			new NotificationCopyEntry<>() {
				@Override
				public NotificationType type() {
					return NotificationType.TASK_ASSIGNED;
				}

				@Override
				public NotificationPrefix prefix() {
					return NotificationPrefix.ASSIGNEE;
				}

				@Override
				public NotificationCopy renderVisible(
					NotificationParams.TaskAssignedParams params,
					NotificationObjectSnapshot.Visible snapshot
				) {
					return NotificationCopy.textOnly("Tiêu đề", "Nội dung");
				}

				@Override
				public NotificationCopy renderHidden(
					NotificationParams.TaskAssignedParams params,
					NotificationObjectSnapshot.Hidden snapshot
				) {
					if (snapshot.attribute("mode") == null) {
						return null;
					}
					if ("throw".equals(snapshot.attribute("mode"))) {
						throw new RuntimeException("hidden boom");
					}
					return new NotificationCopy("T", "B", List.of("https://leak.example/img"));
				}

				@Override
				public NotificationCopy renderFallback(NotificationParams.TaskAssignedParams params) {
					return NotificationCopy.textOnly("Tiêu đề", "Fallback");
				}

				@Override
				public List<NotificationParams.TaskAssignedParams> sampleParams() {
					return List.of(new NotificationParams.TaskAssignedParams(sampleTaskId));
				}

				@Override
				public List<NotificationObjectSnapshot.Hidden> sampleHiddenSnapshots() {
					return Arrays.asList(
						null,
						NotificationObjectSnapshot.hidden(Map.of("mode", "throw")),
						NotificationObjectSnapshot.hidden(Map.of("mode", "image"))
					);
				}
			};
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(badHiddenVerifierEntry)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("hidden-empty")
			.hasMessageContaining("sampleHiddenSnapshots must not contain null entries")
			.hasMessageContaining("renderHidden threw exception")
			.hasMessageContaining("must not include imageUrls");

		// Duplicate & wrong prefix
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(validTaskEntry, validTaskEntry)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("duplicate");
		NotificationCopyEntry<NotificationParams.TaskAssignedParams> wrongPrefix = entry(
			NotificationType.TASK_ASSIGNED,
			NotificationPrefix.RESIDENT,
			(p, s) -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
			p -> NotificationCopy.textOnly("Tiêu đề", "Nội dung"),
			List.of(new NotificationParams.TaskAssignedParams(sampleTaskId))
		);
		assertThatThrownBy(() -> NotificationCopyContractVerifier.verify(List.of(wrongPrefix)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("does not match type prefix");
		assertThatThrownBy(() -> new NotificationCopyEngine(codec, List.of(wrongPrefix)))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("declared prefix");
	}

	@FunctionalInterface
	private interface VisibleRenderer<P extends NotificationParams> {
		NotificationCopy render(P params, NotificationObjectSnapshot.Visible snapshot);
	}

	@FunctionalInterface
	private interface FallbackRenderer<P extends NotificationParams> {
		NotificationCopy render(P params);
	}

	private static <P extends NotificationParams> NotificationCopyEntry<P> entry(
		NotificationType type,
		NotificationPrefix prefix,
		VisibleRenderer<P> visible,
		FallbackRenderer<P> fallback,
		List<P> samples
	) {
		return new NotificationCopyEntry<>() {
			@Override
			public NotificationType type() {
				return type;
			}

			@Override
			public NotificationPrefix prefix() {
				return prefix;
			}

			@Override
			public NotificationCopy renderVisible(P params, NotificationObjectSnapshot.Visible snapshot) {
				return visible.render(params, snapshot);
			}

			@Override
			public NotificationCopy renderFallback(P params) {
				return fallback.render(params);
			}

			@Override
			public List<P> sampleParams() {
				return samples;
			}
		};
	}
}
