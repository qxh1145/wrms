package com.cfrms.api.core.idempotency;

import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
@Profile("test")
@RestController
@RequestMapping("/api/v1/__test/idempotency-groups")
class IdempotencyProbeController {

	private final IdempotencyProbeUseCase probeUseCase;

	IdempotencyProbeController(IdempotencyProbeUseCase probeUseCase) {
		this.probeUseCase = probeUseCase;
	}

	@PostMapping
	ResponseEntity<ProbeResponse> create(
		@RequestHeader(value = IdempotencyHeaders.HEADER_NAME, required = false) String idempotencyKey,
		@RequestBody ProbeHttpRequest body
	) {
		IdempotencyProbeUseCase.ProbeResult result = probeUseCase.execute(
			body.accountId(),
			idempotencyKey,
			new IdempotencyProbeUseCase.ProbeRequest(body.title(), body.failAfterClaim())
		);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(new ProbeResponse(result.groupId(), result.replayed()));
	}

	record ProbeHttpRequest(UUID accountId, String title, boolean failAfterClaim) {
	}

	record ProbeResponse(UUID groupId, boolean replayed) {
	}
}
