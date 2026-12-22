package com.cfrms.api.core.notification;

import java.util.List;

/**
 * Read-time Vietnamese copy renderer registered for a single {@link NotificationType}
 * under its owning {@link NotificationPrefix} (Story 9.1 / AD-10 rule 2).
 */
public interface NotificationCopyEntry<P extends NotificationParams> {

	NotificationType type();

	NotificationPrefix prefix();

	NotificationCopy renderVisible(P params, NotificationObjectSnapshot.Visible snapshot);

	NotificationCopy renderFallback(P params);

	List<P> sampleParams();

	/**
	 * Optional populated visible snapshots exercising attribute- and image-present formatting
	 * paths during {@link NotificationCopyContractVerifier#verify}.
	 */
	default List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
		return List.of();
	}
}
