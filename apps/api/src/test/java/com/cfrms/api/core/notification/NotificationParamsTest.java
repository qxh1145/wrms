package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.RecordComponent;
import java.time.Instant;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cfrms.api.core.auth.Role;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class NotificationParamsTest {

	private static final Set<Class<?>> ALLOWED_MACHINE_TYPES = Set.of(
		UUID.class,
		String.class,
		Integer.class,
		int.class,
		Long.class,
		long.class,
		Boolean.class,
		boolean.class
	);

	private static final Pattern FORBIDDEN_FIELD_NAME = Pattern.compile(
		"(reason|note|name|address|addr|phone|mobile|tel|file|storage|key|url|uri|link|path|"
			+ "message|msg|title|body|description|desc|email|zalo|text|txt|comment|cmt|summary|"
			+ "content|detail|memo|label|caption|feedback|location|lat|lng|latitude|longitude|"
			+ "coord|ward|street|contact|citizen|sender|reporter|author|cccd|nationalid|avatar|"
			+ "photo|image|token|secret|password|remark|explanation|payload|copy)"
	);

	// Deliberately pass a plain JsonMapper to prove NotificationParamsCodec enforces strictness itself.
	private final NotificationParamsCodec codec = new NotificationParamsCodec(JsonMapper.builder().build());

	@Test
	void everyNotificationTypeHasBijectiveDedicatedParamsClassAndValidPrefix() {
		Class<?>[] permitted = NotificationParams.class.getPermittedSubclasses();
		assertThat(permitted).isNotNull();

		Set<Class<?>> boundClasses = Arrays.stream(NotificationType.values())
			.map(NotificationType::paramsClass)
			.collect(Collectors.toSet());

		assertThat(boundClasses).hasSize(NotificationType.values().length);
		assertThat(boundClasses).containsExactlyInAnyOrder(permitted);

		Set<NotificationType> seenTypes = EnumSet.noneOf(NotificationType.class);
		for (NotificationType type : NotificationType.values()) {
			assertThat(type.prefix()).isNotNull();
			assertThat(type.prefix().role()).isNotIn(Role.ADMIN, Role.WARD_LEADER);
			assertThat(type.defaultPushTitle()).isNotBlank();
			assertThat(type.androidChannelId()).isNotBlank();
			assertThat(seenTypes.add(type)).isTrue();
		}

		assertThat(NotificationPrefix.fromRole(Role.ADMIN)).isEmpty();
		assertThat(NotificationPrefix.fromRole(Role.WARD_LEADER)).isEmpty();
		assertThat(NotificationPrefix.fromRole(null)).isEmpty();
		assertThat(NotificationPrefix.fromRole(Role.RESIDENT)).contains(NotificationPrefix.RESIDENT);
		assertThat(NotificationPrefix.fromRole(Role.TASK_ASSIGNEE)).contains(NotificationPrefix.ASSIGNEE);
		assertThat(NotificationPrefix.fromRole(Role.WARD_OFFICER)).contains(NotificationPrefix.OFFICER);
	}

	@Test
	void allParamsRecordsContainOnlyMachineTypedNonPiiFields() {
		for (Class<?> subtype : NotificationParams.class.getPermittedSubclasses()) {
			assertThat(subtype.isRecord())
				.as("%s must be a record", subtype.getSimpleName())
				.isTrue();

			for (RecordComponent component : subtype.getRecordComponents()) {
				Class<?> fieldType = component.getType();
				boolean allowedType = ALLOWED_MACHINE_TYPES.contains(fieldType) || fieldType.isEnum();
				assertThat(allowedType)
					.as("Field %s.%s must use a machine-only type, found %s",
						subtype.getSimpleName(), component.getName(), fieldType.getName())
					.isTrue();

				String lowered = component.getName().toLowerCase(Locale.ROOT);
				assertThat(FORBIDDEN_FIELD_NAME.matcher(lowered).find())
					.as("Field %s.%s must not carry prose, PII, or file keys",
						subtype.getSimpleName(), component.getName())
					.isFalse();
			}
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "RECEIVED", "IN_PROGRESS", "COMPLETED", "REJECTED", "CLOSED" })
	void reportStatusChangedParamsAcceptsCitizenVisibleStatuses(String statusCode) {
		UUID groupId = UUID.randomUUID();
		var params = new NotificationParams.ReportStatusChangedParams(groupId, statusCode);
		assertThat(params.type()).isEqualTo(NotificationType.REPORT_STATUS_CHANGED);
		assertThat(params.reportGroupId()).isEqualTo(groupId);
		assertThat(params.statusCode()).isEqualTo(statusCode);
		assertThat(params.targetObjectId()).contains(groupId);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", " ", "SUBMITTED", "MERGED", "UNKNOWN", "completed", " COMPLETED " })
	void reportStatusChangedParamsRejectsSubmittedMergedBlankPaddedAndUnknownStatuses(String invalidStatus) {
		UUID groupId = UUID.randomUUID();
		assertThatThrownBy(() -> new NotificationParams.ReportStatusChangedParams(groupId, invalidStatus))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "   ", "free text prose", "lowercase_code", "PING-1", "A\u200BB" })
	void systemTestParamsEnforcesMachineCodePattern(String invalidCode) {
		assertThatThrownBy(() -> new NotificationParams.SystemTestParams(invalidCode))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void typedParamsRejectBlankCodesAndNullIdsAndExposeTargetObjectIds() {
		UUID groupId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();

		var assignedParams = new NotificationParams.TaskAssignedParams(taskId);
		assertThat(assignedParams.type()).isEqualTo(NotificationType.TASK_ASSIGNED);
		assertThat(assignedParams.taskId()).isEqualTo(taskId);
		assertThat(assignedParams.targetObjectId()).contains(taskId);

		var onHoldParams = new NotificationParams.TaskOnHoldParams(taskId);
		assertThat(onHoldParams.type()).isEqualTo(NotificationType.TASK_ON_HOLD);
		assertThat(onHoldParams.taskId()).isEqualTo(taskId);
		assertThat(onHoldParams.targetObjectId()).contains(taskId);

		var systemTestParams = new NotificationParams.SystemTestParams("SMOKE_OK_1");
		assertThat(systemTestParams.type()).isEqualTo(NotificationType.SYSTEM_TEST);
		assertThat(systemTestParams.code()).isEqualTo("SMOKE_OK_1");
		assertThat(systemTestParams.targetObjectId()).isEmpty();

		assertThatThrownBy(() -> new NotificationParams.ReportStatusChangedParams(groupId, null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new NotificationParams.ReportStatusChangedParams(null, "RECEIVED"))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationParams.TaskAssignedParams(null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationParams.TaskOnHoldParams(null))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void codecRoundTripsAllParamTypesAndStrictlyRejectsInvalidJsonPayloads() {
		UUID groupId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();

		for (NotificationParams sample : new NotificationParams[] {
			new NotificationParams.ReportStatusChangedParams(groupId, "COMPLETED"),
			new NotificationParams.TaskAssignedParams(taskId),
			new NotificationParams.TaskOnHoldParams(taskId),
			new NotificationParams.SystemTestParams("PING")
		}) {
			String json = codec.serialize(sample);
			NotificationParams decoded = codec.deserialize(sample.type(), json);
			assertThat(decoded).isEqualTo(sample);
		}

		assertThatThrownBy(() -> codec.serialize(null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> codec.deserialize(null, "{}"))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.TASK_ASSIGNED, null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.TASK_ASSIGNED, " "))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.TASK_ASSIGNED, "null"))
			.isInstanceOf(IllegalArgumentException.class);

		// Unknown prose/PII field must be rejected strictly even with plain JsonMapper input.
		String injectedJson = """
			{"reportGroupId":"%s","statusCode":"REJECTED","reason":"sensitive prose"}
			""".formatted(groupId);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.REPORT_STATUS_CHANGED, injectedJson))
			.isInstanceOf(JacksonException.class);

		// Duplicate keys must be rejected.
		String duplicateKeyJson = """
			{"reportGroupId":"%s","statusCode":"RECEIVED","statusCode":"REJECTED"}
			""".formatted(groupId);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.REPORT_STATUS_CHANGED, duplicateKeyJson))
			.isInstanceOf(JacksonException.class);

		// Trailing tokens must be rejected.
		String trailingJson = """
			{"taskId":"%s"} {"extra":true}
			""".formatted(taskId);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.TASK_ASSIGNED, trailingJson))
			.isInstanceOf(JacksonException.class);

		// Invalid status inside JSON payload must be rejected.
		String submittedJson = """
			{"reportGroupId":"%s","statusCode":"SUBMITTED"}
			""".formatted(groupId);
		assertThatThrownBy(() -> codec.deserialize(NotificationType.REPORT_STATUS_CHANGED, submittedJson))
			.isInstanceOf(JacksonException.class);

		// Missing required UUID field must be rejected.
		assertThatThrownBy(() -> codec.deserialize(
			NotificationType.REPORT_STATUS_CHANGED,
			"{\"statusCode\":\"COMPLETED\"}"
		)).isInstanceOf(JacksonException.class);

		// Mismatched type vs JSON payload must fail.
		String taskJson = codec.serialize(new NotificationParams.TaskAssignedParams(taskId));
		assertThatThrownBy(() -> codec.deserialize(NotificationType.REPORT_STATUS_CHANGED, taskJson))
			.isInstanceOf(JacksonException.class);
	}

	@Test
	void notificationCopySnapshotAndRowDataEnforceInvariants() {
		// NotificationCopy invariants
		assertThatThrownBy(() -> NotificationCopy.textOnly(null, "Nội dung"))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NotificationCopy.textOnly("   ", "Nội dung"))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NotificationCopy.textOnly("Tiêu đề", null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NotificationCopy.textOnly("Tiêu đề", "  "))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new NotificationCopy("Tiêu đề", "Nội dung", List.of(" ")))
			.isInstanceOf(IllegalArgumentException.class);

		NotificationCopy emptyImgs = new NotificationCopy("Tiêu đề", "Nội dung", null);
		assertThat(emptyImgs.imageUrls()).isEmpty();
		assertThat(emptyImgs.targetAccessible()).isTrue();
		assertThat(emptyImgs.withoutImages()).isSameAs(emptyImgs);

		NotificationCopy inaccessibleCopy = NotificationCopy.inaccessible("Thông báo", "Nội dung");
		assertThat(inaccessibleCopy.targetAccessible()).isFalse();
		assertThat(inaccessibleCopy.imageUrls()).isEmpty();
		assertThatThrownBy(() -> new NotificationCopy("Tiêu đề", "Nội dung", List.of("https://example.invalid/a"), false))
			.isInstanceOf(IllegalArgumentException.class);

		NotificationCopy withImgs = new NotificationCopy("Tiêu đề", "Nội dung", List.of("https://example.invalid/a"));
		assertThatThrownBy(() -> withImgs.imageUrls().add("https://example.invalid/b"))
			.isInstanceOf(UnsupportedOperationException.class);
		assertThat(withImgs.withoutImages().imageUrls()).isEmpty();
		assertThat(withImgs.withoutImages().title()).isEqualTo("Tiêu đề");
		assertThat(withImgs.withoutImages().targetAccessible()).isTrue();
		assertThat(withImgs.withTargetAccessible(false).targetAccessible()).isFalse();
		assertThat(withImgs.withTargetAccessible(false).imageUrls()).isEmpty();

		// NotificationObjectSnapshot.Visible & Hidden invariants
		assertThat(NotificationObjectSnapshot.visible(null).attributes()).isEmpty();
		assertThat(NotificationObjectSnapshot.visible(null, null).signedImageUrls()).isEmpty();
		assertThat(NotificationObjectSnapshot.hidden().allowedAttributes()).isEmpty();
		assertThat(NotificationObjectSnapshot.hidden(null).allowedAttributes()).isEmpty();
		assertThat(NotificationObjectSnapshot.visible(Map.of()).visibility())
			.isEqualTo(NotificationTargetVisibility.VISIBLE);
		assertThat(NotificationObjectSnapshot.hidden().visibility())
			.isEqualTo(NotificationTargetVisibility.HIDDEN);
		assertThat(NotificationObjectSnapshot.outOfScope().visibility())
			.isEqualTo(NotificationTargetVisibility.OUT_OF_SCOPE);

		Map<String, String> hiddenMutable = new HashMap<>();
		hiddenMutable.put("  rejectionReason\u2003", "  Ảnh mờ\u2003");
		hiddenMutable.put("blankVal", "   ");
		hiddenMutable.put("nullVal", null);
		NotificationObjectSnapshot.Hidden hiddenSnapshot = NotificationObjectSnapshot.hidden(hiddenMutable);
		hiddenMutable.put("rejectionReason", "mutated");
		assertThat(hiddenSnapshot.attribute("rejectionReason")).isEqualTo("Ảnh mờ");
		assertThat(hiddenSnapshot.attribute("blankVal")).isNull();
		assertThat(hiddenSnapshot.attribute("nullVal")).isNull();
		assertThatThrownBy(() -> hiddenSnapshot.allowedAttributes().put("x", "y"))
			.isInstanceOf(UnsupportedOperationException.class);
		Map<String, String> hiddenDup = new HashMap<>();
		hiddenDup.put("rejectionReason", "a");
		hiddenDup.put(" rejectionReason ", "b");
		assertThatThrownBy(() -> NotificationObjectSnapshot.hidden(hiddenDup))
			.isInstanceOf(IllegalArgumentException.class);

		Map<String, String> mutable = new HashMap<>();
		mutable.put("  keyA\u2003", "  valA\u2003");
		mutable.put("blankVal", "   ");
		mutable.put("nullVal", null);
		NotificationObjectSnapshot.Visible snapshot = NotificationObjectSnapshot.visible(
			mutable,
			List.of("  https://example.invalid/1  ")
		);
		mutable.put("keyA", "mutated");
		assertThat(snapshot.attribute("keyA")).isEqualTo("valA");
		assertThat(snapshot.attribute("blankVal")).isNull();
		assertThat(snapshot.attribute("nullVal")).isNull();
		assertThat(snapshot.signedImageUrls()).containsExactly("https://example.invalid/1");
		assertThatThrownBy(() -> snapshot.attributes().put("x", "y"))
			.isInstanceOf(UnsupportedOperationException.class);
		assertThatThrownBy(() -> snapshot.signedImageUrls().add("x"))
			.isInstanceOf(UnsupportedOperationException.class);

		Map<String, String> dupAfterStrip = new HashMap<>();
		dupAfterStrip.put("k", "v1");
		dupAfterStrip.put(" k ", "v2");
		assertThatThrownBy(() -> NotificationObjectSnapshot.visible(dupAfterStrip))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NotificationObjectSnapshot.visible(Map.of(" ", "v")))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NotificationObjectSnapshot.visible(Map.of(), List.of("   ")))
			.isInstanceOf(IllegalArgumentException.class);

		// NotificationRowData invariants
		UUID id = UUID.randomUUID();
		Instant now = Instant.parse("2026-12-23T00:00:00Z");
		var row = new NotificationRowData(id, id, NotificationType.TASK_ASSIGNED, id, "{}", now, null);
		assertThat(row.readAt()).isNull();
		var readRow = new NotificationRowData(id, id, NotificationType.TASK_ASSIGNED, id, "{}", now, now);
		assertThat(readRow.readAt()).isEqualTo(now);
		assertThatThrownBy(() -> new NotificationRowData(null, id, NotificationType.TASK_ASSIGNED, id, "{}", now, null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationRowData(id, null, NotificationType.TASK_ASSIGNED, id, "{}", now, null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationRowData(id, id, null, id, "{}", now, null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationRowData(id, id, NotificationType.TASK_ASSIGNED, null, "{}", now, null))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new NotificationRowData(id, id, NotificationType.TASK_ASSIGNED, id, " ", now, null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new NotificationRowData(id, id, NotificationType.TASK_ASSIGNED, id, "{}", null, null))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void notificationTypesExposeFixedSafePushTitlesAndOnHoldPriority() {
		assertThat(NotificationType.TASK_ON_HOLD.isHighPriorityPush()).isTrue();
		assertThat(NotificationType.TASK_ON_HOLD.defaultPushTitle())
			.isEqualTo("Dừng xử lý, không tiếp xúc chất thải, rời hiện trường");
		assertThat(NotificationType.TASK_ON_HOLD.androidChannelId())
			.isEqualTo(NotificationType.CHANNEL_HAZARD_URGENT);

		assertThat(NotificationType.TASK_ASSIGNED.isHighPriorityPush()).isFalse();
		assertThat(NotificationType.TASK_ASSIGNED.androidChannelId())
			.isEqualTo(NotificationType.CHANNEL_TASK_DEFAULT);
		assertThat(NotificationType.REPORT_STATUS_CHANGED.isHighPriorityPush()).isFalse();
		assertThat(NotificationType.REPORT_STATUS_CHANGED.androidChannelId())
			.isEqualTo(NotificationType.CHANNEL_TASK_DEFAULT);
		assertThat(NotificationType.SYSTEM_TEST.isHighPriorityPush()).isFalse();
		assertThat(NotificationType.SYSTEM_TEST.androidChannelId())
			.isEqualTo(NotificationType.CHANNEL_TASK_DEFAULT);
	}
}
