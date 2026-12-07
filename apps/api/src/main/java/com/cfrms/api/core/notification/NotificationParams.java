package com.cfrms.api.core.notification;

import java.util.Objects;
import java.util.UUID;

/**
 * Typed structured parameters for {@code notification} rows (AD-10 rule 2).
 * Contains only IDs, enum/status codes, and fixed machine codes — never user-facing prose,
 * names, addresses, or storage keys.
 */
public sealed interface NotificationParams permits
	NotificationParams.ReportStatusChangedParams,
	NotificationParams.TaskAssignedParams,
	NotificationParams.TaskOnHoldParams,
	NotificationParams.SystemTestParams {

	NotificationType type();

	record ReportStatusChangedParams(UUID reportGroupId, String statusCode) implements NotificationParams {

		public ReportStatusChangedParams {
			Objects.requireNonNull(reportGroupId, "reportGroupId");
			if (statusCode == null || statusCode.isBlank()) {
				throw new IllegalArgumentException("statusCode must not be blank");
			}
		}

		@Override
		public NotificationType type() {
			return NotificationType.REPORT_STATUS_CHANGED;
		}
	}

	record TaskAssignedParams(UUID taskId) implements NotificationParams {

		public TaskAssignedParams {
			Objects.requireNonNull(taskId, "taskId");
		}

		@Override
		public NotificationType type() {
			return NotificationType.TASK_ASSIGNED;
		}
	}

	record TaskOnHoldParams(UUID taskId) implements NotificationParams {

		public TaskOnHoldParams {
			Objects.requireNonNull(taskId, "taskId");
		}

		@Override
		public NotificationType type() {
			return NotificationType.TASK_ON_HOLD;
		}
	}

	record SystemTestParams(String code) implements NotificationParams {

		public SystemTestParams {
			if (code == null || code.isBlank()) {
				throw new IllegalArgumentException("code must not be blank");
			}
		}

		@Override
		public NotificationType type() {
			return NotificationType.SYSTEM_TEST;
		}
	}
}
