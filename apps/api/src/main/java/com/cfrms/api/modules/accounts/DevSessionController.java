package com.cfrms.api.modules.accounts;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.SessionService;

import jakarta.validation.Valid;

/**
 * Local-only session issuer so Web, Mini App, and mobile shells (Stories 0.12–0.14) can
 * exercise authenticated flows before Epic 1 login exists. Absent outside {@code local}.
 */
@RestController
@Profile("local")
@RequestMapping("/api/v1/auth")
public class DevSessionController {

	private final DevSessionUseCase devSessionUseCase;
	private final SessionService sessionService;

	public DevSessionController(DevSessionUseCase devSessionUseCase, SessionService sessionService) {
		this.devSessionUseCase = devSessionUseCase;
		this.sessionService = sessionService;
	}

	@PostMapping("/dev-session")
	public ResponseEntity<DevSessionResponse> createDevSession(@Valid @RequestBody DevSessionRequest request) {
		DevSessionUseCase.IssuedDevSession issued = devSessionUseCase.issue(request);
		CreatedSession created = issued.createdSession();

		if (created.clientType().usesCookie()) {
			String setCookie = sessionService.buildWebSessionCookie(created.rawToken()).toString();
			return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, setCookie)
				.body(new DevSessionResponse(
					issued.userId(),
					issued.role(),
					created.clientType(),
					null,
					created.expiresAt()
				));
		}

		return ResponseEntity.ok(new DevSessionResponse(
			issued.userId(),
			issued.role(),
			created.clientType(),
			created.rawToken(),
			created.expiresAt()
		));
	}
}
