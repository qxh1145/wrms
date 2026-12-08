package com.cfrms.api.core.notification;

/**
 * Compile-time catalog of notification types persisted in {@code notification} (Story 0.11 / AD-10).
 * Story implementations that emit new notifications add enum constants here while user-facing copy
 * formatting lives in Epic 9.
 */
public enum NotificationType {

	REPORT_STATUS_CHANGED("Cập nhật trạng thái phản ánh", false, NotificationType.CHANNEL_TASK_DEFAULT),
	TASK_ASSIGNED("Nhiệm vụ mới", false, NotificationType.CHANNEL_TASK_DEFAULT),
	TASK_ON_HOLD("Dừng xử lý, không tiếp xúc chất thải, rời hiện trường", true, NotificationType.CHANNEL_HAZARD_URGENT),
	SYSTEM_TEST("Thông báo hệ thống", false, NotificationType.CHANNEL_TASK_DEFAULT);

	public static final String CHANNEL_HAZARD_URGENT = "wrms_hazard_urgent";
	public static final String CHANNEL_TASK_DEFAULT = "wrms_task_default";

	private final String defaultPushTitle;
	private final boolean highPriorityPush;
	private final String androidChannelId;

	NotificationType(String defaultPushTitle, boolean highPriorityPush, String androidChannelId) {
		this.defaultPushTitle = defaultPushTitle;
		this.highPriorityPush = highPriorityPush;
		this.androidChannelId = androidChannelId;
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
