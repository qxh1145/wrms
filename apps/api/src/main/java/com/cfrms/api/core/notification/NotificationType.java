package com.cfrms.api.core.notification;

/**
 * Compile-time catalog of notification types persisted in {@code notification} (Story 0.11 / AD-10).
 * Story implementations that emit new notifications add enum constants here while user-facing copy
 * formatting lives in Epic 9.
 */
public enum NotificationType {

	REPORT_STATUS_CHANGED("Cập nhật trạng thái phản ánh", false),
	TASK_ASSIGNED("Nhiệm vụ mới", false),
	TASK_ON_HOLD("Dừng xử lý, không tiếp xúc chất thải, rời hiện trường", true),
	SYSTEM_TEST("Thông báo hệ thống", false);

	private final String defaultPushTitle;
	private final boolean highPriorityPush;

	NotificationType(String defaultPushTitle, boolean highPriorityPush) {
		this.defaultPushTitle = defaultPushTitle;
		this.highPriorityPush = highPriorityPush;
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
}
