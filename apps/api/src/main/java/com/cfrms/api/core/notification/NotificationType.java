package com.cfrms.api.core.notification;

import java.util.Objects;

/**
 * Compile-time catalog of notification types persisted in {@code notification} (Story 0.11 / AD-10).
 * Story implementations that emit new notifications add enum constants here while user-facing copy
 * formatting lives in Epic 9 (Story 9.1 / 9.3 / 9.6 / 9.8).
 *
 * <p>No constant targets {@code ADMIN} or {@code WARD_LEADER}; {@link NotificationPrefix} enforces
 * this structurally.
 */
public enum NotificationType {

	REPORT_STATUS_CHANGED(
		NotificationPrefix.RESIDENT,
		NotificationParams.ReportStatusChangedParams.class,
		"Cập nhật trạng thái phản ánh",
		false,
		NotificationType.CHANNEL_TASK_DEFAULT
	),
	TASK_ASSIGNED(
		NotificationPrefix.ASSIGNEE,
		NotificationParams.TaskAssignedParams.class,
		"Nhiệm vụ mới",
		false,
		NotificationType.CHANNEL_TASK_DEFAULT
	),
	TASK_ON_HOLD(
		NotificationPrefix.ASSIGNEE,
		NotificationParams.TaskOnHoldParams.class,
		"Dừng xử lý, không tiếp xúc chất thải, rời hiện trường",
		true,
		NotificationType.CHANNEL_HAZARD_URGENT
	),
	SYSTEM_TEST(
		NotificationPrefix.RESIDENT,
		NotificationParams.SystemTestParams.class,
		"Thông báo hệ thống",
		false,
		NotificationType.CHANNEL_TASK_DEFAULT
	);

	public static final String CHANNEL_HAZARD_URGENT = "wrms_hazard_urgent";
	public static final String CHANNEL_TASK_DEFAULT = "wrms_task_default";

	private final NotificationPrefix prefix;
	private final Class<? extends NotificationParams> paramsClass;
	private final String defaultPushTitle;
	private final boolean highPriorityPush;
	private final String androidChannelId;

	NotificationType(
		NotificationPrefix prefix,
		Class<? extends NotificationParams> paramsClass,
		String defaultPushTitle,
		boolean highPriorityPush,
		String androidChannelId
	) {
		this.prefix = Objects.requireNonNull(prefix, "prefix");
		this.paramsClass = Objects.requireNonNull(paramsClass, "paramsClass");
		if (defaultPushTitle == null || defaultPushTitle.isBlank()) {
			throw new IllegalArgumentException("defaultPushTitle must not be blank for " + name());
		}
		if (androidChannelId == null || androidChannelId.isBlank()) {
			throw new IllegalArgumentException("androidChannelId must not be blank for " + name());
		}
		this.defaultPushTitle = defaultPushTitle;
		this.highPriorityPush = highPriorityPush;
		this.androidChannelId = androidChannelId;
	}

	/**
	 * Audience prefix that owns read-time copy rendering for this notification type (Story 9.1).
	 */
	public NotificationPrefix prefix() {
		return prefix;
	}

	/**
	 * Dedicated typed parameter record bound 1-to-1 to this notification type (AD-10 rule 2).
	 */
	public Class<? extends NotificationParams> paramsClass() {
		return paramsClass;
	}

	/**
	 * Fixed, non-PII push title per notification type (AD-10 rule 5).
	 */
	public String defaultPushTitle() {
		return defaultPushTitle;
	}

	/**
	 * Whether FCM push must use high Android delivery priority (AD-10 rule 5 / FR-33).
	 */
	public boolean isHighPriorityPush() {
		return highPriorityPush;
	}

	/**
	 * Android notification channel ID allowing urgent hazard alerts to bypass default channel
	 * muting (Story 0.11 / Mobile UX).
	 */
	public String androidChannelId() {
		return androidChannelId;
	}
}
