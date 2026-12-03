package com.cfrms.api.core.health;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Anonymous operational health check under the shared {@code /health} prefix (AD-2).
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

	private final DatabaseHealthProbe databaseHealthProbe;
	private final AiHealthProbe aiHealthProbe;

	public HealthController(DatabaseHealthProbe databaseHealthProbe, AiHealthProbe aiHealthProbe) {
		this.databaseHealthProbe = databaseHealthProbe;
		this.aiHealthProbe = aiHealthProbe;
	}

	@GetMapping
	public ResponseEntity<HealthResponse> health() {
		boolean dbUp = databaseHealthProbe.isAvailable();
		boolean aiUp = aiHealthProbe.isAvailable();
		HealthStatus db = dbUp ? HealthStatus.UP : HealthStatus.DOWN;
		HealthStatus ai = aiUp ? HealthStatus.UP : HealthStatus.DOWN;
		HealthStatus status = dbUp && aiUp ? HealthStatus.UP : HealthStatus.DOWN;
		HttpStatus httpStatus = dbUp && aiUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
		return ResponseEntity.status(httpStatus).body(new HealthResponse(status, db, ai));
	}
}
