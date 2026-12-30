package com.cfrms.api.core.notification;

/**
 * Visibility state of the object referenced by a notification row when evaluated through the
 * reader prefix's row scope (Story 9.1 / AD-2 rule 5, AD-10 rule 7, AD-15).
 */
public enum NotificationTargetVisibility {
	VISIBLE,
	HIDDEN,
	OUT_OF_SCOPE
}
