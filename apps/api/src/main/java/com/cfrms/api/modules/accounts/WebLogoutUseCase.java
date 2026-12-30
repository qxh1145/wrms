package com.cfrms.api.modules.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.notification.NotificationService;

/**
 * Revokes the current authenticated session during logout and optionally removes this
 * device's FCM token when it still belongs to the logout actor (Stories 1.3 and 1.6, AD-5, AD-10).
 */
@Service
public class WebLogoutUseCase {

	private final SessionService sessionService;
	private final NotificationService notificationService;

	WebLogoutUseCase(SessionService sessionService, NotificationService notificationService) {
		this.sessionService = sessionService;
		this.notificationService = notificationService;
	}

	@Transactional
	public void logout(AuthenticatedActor actor) {
		logout(actor, null);
	}

	@Transactional
	public void logout(AuthenticatedActor actor, String deviceToken) {
		sessionService.revokeSession(actor.sessionId());
		if (deviceToken != null && !deviceToken.isBlank()) {
			notificationService.removeDeviceTokenIfOwned(actor.userId(), deviceToken);
		}
	}
}
