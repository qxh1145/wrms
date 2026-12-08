package com.cfrms.api.core.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class NotificationParamsTest {

	@Test
	void typedParamsRejectBlankCodesAndPreserveMachineFields() {
		UUID groupId = UUID.randomUUID();
		UUID taskId = UUID.randomUUID();

		var statusParams = new NotificationParams.ReportStatusChangedParams(groupId, "IN_PROGRESS");
		assertThat(statusParams.type()).isEqualTo(NotificationType.REPORT_STATUS_CHANGED);
		assertThat(statusParams.reportGroupId()).isEqualTo(groupId);
		assertThat(statusParams.statusCode()).isEqualTo("IN_PROGRESS");

		var assignedParams = new NotificationParams.TaskAssignedParams(taskId);
		assertThat(assignedParams.type()).isEqualTo(NotificationType.TASK_ASSIGNED);
		assertThat(assignedParams.taskId()).isEqualTo(taskId);

		var onHoldParams = new NotificationParams.TaskOnHoldParams(taskId);
		assertThat(onHoldParams.type()).isEqualTo(NotificationType.TASK_ON_HOLD);
		assertThat(onHoldParams.taskId()).isEqualTo(taskId);

		var systemTestParams = new NotificationParams.SystemTestParams("SMOKE_OK");
		assertThat(systemTestParams.type()).isEqualTo(NotificationType.SYSTEM_TEST);
		assertThat(systemTestParams.code()).isEqualTo("SMOKE_OK");

		assertThatThrownBy(() -> new NotificationParams.ReportStatusChangedParams(groupId, " "))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new NotificationParams.SystemTestParams(""))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new NotificationParams.TaskAssignedParams(null))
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
