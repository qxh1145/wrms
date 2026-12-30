package com.cfrms.api.modules.assignee;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.notification.NotificationService;

/**
 * Registers or reassigns an FCM device token for the authenticated {@code TASK_ASSIGNEE}
 * (Story 1.6, AD-10).
 */
@Service
public class RegisterDeviceTokenUseCase {

	private final NotificationService notificationService;

	RegisterDeviceTokenUseCase(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@Transactional
	public void register(AuthenticatedActor actor, String token) {
		notificationService.registerDeviceToken(actor.userId(), token);
	}
}
