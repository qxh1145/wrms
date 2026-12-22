package com.cfrms.api.core.notification;

import java.util.UUID;

import com.cfrms.api.core.auth.AuthenticatedActor;

/**
 * Supplies the live visibility and attributes of a notification target object through the
 * caller prefix's row scope (Story 9.1 / AD-2 rule 5, AD-10 rule 2).
 *
 * <p>When rendering a list page (Stories 9.3, 9.6, 9.8), callers should prefetch target objects
 * in batch before mapping rows so this resolver reads from an in-memory map rather than issuing
 * one SQL query per notification row (avoiding N+1 queries).
 */
@FunctionalInterface
public interface NotificationObjectResolver {

	NotificationObjectSnapshot resolve(
		NotificationPrefix prefix,
		AuthenticatedActor actor,
		NotificationType type,
		UUID objectId,
		NotificationParams params
	);
}
