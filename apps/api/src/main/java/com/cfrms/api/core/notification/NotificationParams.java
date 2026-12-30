package com.cfrms.api.core.notification;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Typed structured parameters for {@code notification} rows (AD-10 rule 2).
 * Contains only IDs, enum/status codes, counts, and fixed machine codes — never user-facing prose,
 * reasons, notes, names, addresses, phone numbers, or storage keys.
 */
public sealed interface NotificationParams permits
	NotificationParams.ReportStatusChangedParams,
	NotificationParams.TaskAssignedParams,
	NotificationParams.TaskOnHoldParams,
	NotificationParams.SystemTestParams {

	NotificationType type();

	/**
	 * Returns the primary target entity ID carried in these parameters when applicable so callers
	 * can verify consistency with {@code notification.object_id}.
	 */
	default Optional<UUID> targetObjectId() {
		return Optional.empty();
	}

	record ReportStatusChangedParams(UUID reportGroupId, String statusCode) implements NotificationParams {

		/**
		 * Allowed citizen-visible target statuses for {@code REPORT_STATUS_CHANGED} (Story 9.1 / 9.3).
		 * {@code SUBMITTED} and {@code MERGED} are explicitly excluded.
		 */
		public static final Set<String> ALLOWED_STATUS_CODES = Set.of(
			"RECEIVED",
			"IN_PROGRESS",
			"COMPLETED",
			"REJECTED",
			"CLOSED"
		);

		public ReportStatusChangedParams {
			Objects.requireNonNull(reportGroupId, "reportGroupId");
			if (statusCode == null || statusCode.isBlank()) {
				throw new IllegalArgumentException("statusCode must not be blank");
			}
			if (!ALLOWED_STATUS_CODES.contains(statusCode)) {
				throw new IllegalArgumentException(
					"statusCode must be one of " + ALLOWED_STATUS_CODES + ", got: " + statusCode
				);
			}
		}

		@Override
		public NotificationType type() {
			return NotificationType.REPORT_STATUS_CHANGED;
		}

		@Override
		public Optional<UUID> targetObjectId() {
			return Optional.of(reportGroupId);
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

		@Override
		public Optional<UUID> targetObjectId() {
			return Optional.of(taskId);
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

		@Override
		public Optional<UUID> targetObjectId() {
			return Optional.of(taskId);
		}
	}

	record SystemTestParams(String code) implements NotificationParams {

		private static final Pattern MACHINE_CODE = Pattern.compile("^[A-Z0-9_]{1,64}$");

		public SystemTestParams {
			if (code == null || !MACHINE_CODE.matcher(code).matches()) {
				throw new IllegalArgumentException(
					"code must match " + MACHINE_CODE.pattern() + ", got: " + code
				);
			}
		}

		@Override
		public NotificationType type() {
			return NotificationType.SYSTEM_TEST;
		}
	}
}
