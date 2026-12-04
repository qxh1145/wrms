package com.cfrms.api.core.idempotency;

import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.lifecycle.LifecycleActor;
import com.cfrms.api.core.lifecycle.ReportGroupSnapshot;
import com.cfrms.api.core.lifecycle.SampleLifecycleCommands;

@Profile("test")
@Service
class IdempotencyProbeUseCase {

	static final String COMMAND_NAME = "PROBE_CREATE_GROUP";

	private final IdempotencyService idempotencyService;
	private final SampleLifecycleCommands sampleLifecycleCommands;

	IdempotencyProbeUseCase(IdempotencyService idempotencyService, SampleLifecycleCommands sampleLifecycleCommands) {
		this.idempotencyService = idempotencyService;
		this.sampleLifecycleCommands = sampleLifecycleCommands;
	}

	@Transactional
	public ProbeResult execute(UUID accountId, String idempotencyKey, ProbeRequest request) {
		IdempotencyOutcome outcome = idempotencyService.claim(accountId, COMMAND_NAME, idempotencyKey, request);
		if (outcome instanceof IdempotencyOutcome.Replayed(UUID resourceId)) {
			return new ProbeResult(resourceId, true);
		}
		UUID claimId = ((IdempotencyOutcome.Claimed) outcome).claimId();

		ReportGroupSnapshot created = sampleLifecycleCommands.createSampleGroup(
			LifecycleActor.user(accountId, Role.RESIDENT),
			null
		);
		if (request.failAfterClaim()) {
			throw new BusinessException(ApiErrorCode.CONFLICT, "Simulated failure after idempotency claim.");
		}
		idempotencyService.recordResourceId(claimId, created.id());
		return new ProbeResult(created.id(), false);
	}

	record ProbeRequest(String title, boolean failAfterClaim) {
	}

	record ProbeResult(UUID groupId, boolean replayed) {
	}
}
