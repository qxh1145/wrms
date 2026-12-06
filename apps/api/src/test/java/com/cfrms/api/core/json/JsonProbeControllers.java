package com.cfrms.api.core.json;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only JSON probe endpoints (profile {@code test}).
 */
@Profile("test")
@Hidden
@RestController
@RequestMapping("/api/v1/__test/json")
public class JsonProbeControllers {

	@PostMapping(path = "/echo", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public JsonProbeResponse echo(@RequestBody JsonProbeRequest request) {
		return new JsonProbeResponse(request.label(), request.observedAt(), request.businessDate(), request.phase());
	}

	public enum Phase {
		DRAFT,
		ACTIVE
	}

	public record JsonProbeRequest(String label, Instant observedAt, LocalDate businessDate, Phase phase) {
	}

	public record JsonProbeResponse(String label, Instant observedAt, LocalDate businessDate, Phase phase) {
	}
}
