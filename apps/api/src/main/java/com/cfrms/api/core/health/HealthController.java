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

	public HealthController(DatabaseHealthProbe databaseHealthProbe) {
		this.databaseHealthProbe = databaseHealthProbe;
	}

	@GetMapping
	public ResponseEntity<HealthResponse> health() {
		boolean dbUp = databaseHealthProbe.isAvailable();
		HealthStatus db = dbUp ? HealthStatus.UP : HealthStatus.DOWN;
		HealthStatus status = db;
		HttpStatus httpStatus = dbUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
		return ResponseEntity.status(httpStatus).body(new HealthResponse(status, db));
	}
}
