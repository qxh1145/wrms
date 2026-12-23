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

	/**
	 * Renders copy when the target remains in the caller's scope but is field-redacted under
	 * AD-15 rule 2 (for example a {@code REJECTED} report keeping its rejection reason without
	 * description, coordinates, address, or images). Defaults to {@link #renderFallback}.
	 */
	default NotificationCopy renderHidden(P params, NotificationObjectSnapshot.Hidden snapshot) {
		return renderFallback(params);
	}

	NotificationCopy renderFallback(P params);

	List<P> sampleParams();

	/**
	 * Optional populated visible snapshots exercising attribute- and image-present formatting
	 * paths during {@link NotificationCopyContractVerifier#verify}.
	 */
	default List<NotificationObjectSnapshot.Visible> sampleVisibleSnapshots() {
		return List.of();
	}

	/**
	 * Optional field-redacted {@link NotificationObjectSnapshot.Hidden} snapshots exercising
	 * allowed-attribute formatting paths (e.g. {@code REJECTED} rejection reason) during
	 * {@link NotificationCopyContractVerifier#verify}.
	 */
	default List<NotificationObjectSnapshot.Hidden> sampleHiddenSnapshots() {
		return List.of();
	}
}
