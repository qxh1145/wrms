package com.cfrms.api.core.health;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Anonymous operational health check under the shared {@code /health} prefix (AD-2).
 */
@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health")
public class HealthController {

	private static final Logger log = LoggerFactory.getLogger(HealthController.class);

	private final DatabaseHealthProbe databaseHealthProbe;
	private final AiHealthProbe aiHealthProbe;
	private final JobRunHealthProbe jobRunHealthProbe;

	public HealthController(
		DatabaseHealthProbe databaseHealthProbe,
		AiHealthProbe aiHealthProbe,
		JobRunHealthProbe jobRunHealthProbe
	) {
		this.databaseHealthProbe = databaseHealthProbe;
		this.aiHealthProbe = aiHealthProbe;
		this.jobRunHealthProbe = jobRunHealthProbe;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Database health", description = "Anonymous readiness probe. HTTP 503 keeps a HealthResponse body when the database is down.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Database reachable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = HealthResponse.class))),
		@ApiResponse(responseCode = "503", description = "Database unavailable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = HealthResponse.class))),
		@ApiResponse(responseCode = "500", description = "Unexpected error",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<HealthResponse> health() {
		boolean dbUp = databaseHealthProbe.isAvailable();
		boolean aiUp = aiHealthProbe.isAvailable();
		List<JobHealthSummary> jobs = dbUp ? safelyLatestJobRuns() : List.of();
		HealthStatus db = dbUp ? HealthStatus.UP : HealthStatus.DOWN;
		HealthStatus ai = aiUp ? HealthStatus.UP : HealthStatus.DOWN;
		HealthStatus status = dbUp ? HealthStatus.UP : HealthStatus.DOWN;
		HttpStatus httpStatus = dbUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
		return ResponseEntity.status(httpStatus).body(new HealthResponse(status, db, ai, jobs));
	}

	private List<JobHealthSummary> safelyLatestJobRuns() {
		try {
			List<JobHealthSummary> summaries = jobRunHealthProbe.latestJobRuns();
			return summaries != null ? List.copyOf(summaries) : List.of();
		}
		catch (RuntimeException ex) {
			log.warn("Failed to read latest job run summaries for health probe: {}", ex.getClass().getSimpleName());
			return List.of();
		}
	}
}
