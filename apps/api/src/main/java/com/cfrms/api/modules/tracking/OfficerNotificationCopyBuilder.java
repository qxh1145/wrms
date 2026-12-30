package com.cfrms.api.modules.tracking;

import java.util.List;
import java.util.Objects;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.notification.NotificationCopy;
import com.cfrms.api.core.notification.NotificationCopyEngine;
import com.cfrms.api.core.notification.NotificationCopyEntry;
import com.cfrms.api.core.notification.NotificationObjectResolver;
import com.cfrms.api.core.notification.NotificationObjectSnapshot;
import com.cfrms.api.core.notification.NotificationParams;
import com.cfrms.api.core.notification.NotificationPrefix;
import com.cfrms.api.core.notification.NotificationRowData;

/**
 * Read-time Vietnamese notification copy builder for the {@code /officer} prefix
 * (Story 9.1 / AD-2, AD-10 rule 7). Only {@code WARD_OFFICER} may render officer notifications;
 * {@code WARD_LEADER} and {@code ADMIN} are rejected with 403.
 *
 * <p>Officer notification copy entries ({@code GROUP_ASSIGNED}, {@code TASK_DECLINED},
 * {@code TASK_OVERDUE}, etc.) are registered here in Story 9.8.
 */
public class OfficerNotificationCopyBuilder {

	private final NotificationCopyEngine engine;

	public OfficerNotificationCopyBuilder(NotificationCopyEngine engine) {
		this.engine = Objects.requireNonNull(engine, "engine");
	}

	/**
	 * Returns starter copy entries owned by {@code /officer}. Currently empty until Story 9.8
	 * introduces officer-facing {@link com.cfrms.api.core.notification.NotificationType} constants.
	 */
	public static List<NotificationCopyEntry<?>> entries() {
		return List.of();
	}

	public NotificationCopy render(
		AuthenticatedActor actor,
		NotificationRowData row,
		NotificationObjectResolver resolver
	) {
		return engine.render(NotificationPrefix.OFFICER, actor, row, resolver);
	}

	public NotificationCopy renderForSnapshot(
		NotificationParams params,
		NotificationObjectSnapshot snapshot
	) {
		return engine.renderForSnapshot(NotificationPrefix.OFFICER, params, snapshot);
	}
}
