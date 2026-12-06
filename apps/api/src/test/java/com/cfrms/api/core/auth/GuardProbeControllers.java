package com.cfrms.api.core.auth;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Test-only endpoints spanning the allowed API prefixes to exercise role guards,
 * {@code WARD_LEADER} read-only restrictions, and {@code SessionAuthenticationFilter}.
 */
@Hidden
@Profile("test")
@RestController
public class GuardProbeControllers {

	@GetMapping("/api/v1/resident/__test-guard")
	public Map<String, Object> residentGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/resident/__test-guard")
	public Map<String, Object> residentPost(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@GetMapping("/api/v1/assignee/__test-guard")
	public Map<String, Object> assigneeGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/assignee/__test-guard")
	public Map<String, Object> assigneePost(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@RequestMapping(path = "/api/v1/officer/queue", method = { RequestMethod.GET, RequestMethod.HEAD })
	public Map<String, Object> officerQueue(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@RequestMapping(path = "/api/v1/officer/__test-guard", method = { RequestMethod.GET, RequestMethod.HEAD })
	public Map<String, Object> officerGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/officer/__test-guard")
	public Map<String, Object> officerPost(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PutMapping("/api/v1/officer/__test-guard")
	public Map<String, Object> officerPut(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@DeleteMapping("/api/v1/officer/__test-guard")
	public Map<String, Object> officerDelete(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@GetMapping("/api/v1/admin/__test-guard")
	public Map<String, Object> adminGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/admin/__test-guard")
	public Map<String, Object> adminPost(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@GetMapping("/api/v1/me/__test-guard")
	public Map<String, Object> meGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@GetMapping("/api/v1/config/__test-guard")
	public Map<String, Object> configGet(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/uploads/__test-guard")
	public Map<String, Object> uploadsPost(@AuthenticationPrincipal AuthenticatedActor actor) {
		return actorPayload(actor);
	}

	@PostMapping("/api/v1/auth/__test-login")
	public Map<String, Object> authTestLogin() {
		return Map.of("ok", true);
	}

	private static Map<String, Object> actorPayload(AuthenticatedActor actor) {
		return Map.of(
			"userId", actor.userId().toString(),
			"role", actor.role().name(),
			"clientType", actor.clientType().name(),
			"sessionId", actor.sessionId().toString()
		);
	}
}
