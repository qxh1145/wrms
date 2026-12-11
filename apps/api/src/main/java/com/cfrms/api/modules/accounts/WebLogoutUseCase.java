package com.cfrms.api.modules.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.SessionService;

/**
 * Revokes the current authenticated session during logout (Story 1.3, AD-5).
 */
@Service
public class WebLogoutUseCase {

	private final SessionService sessionService;

	WebLogoutUseCase(SessionService sessionService) {
		this.sessionService = sessionService;
	}

	@Transactional
	public void logout(AuthenticatedActor actor) {
		sessionService.revokeSession(actor.sessionId());
	}
}
