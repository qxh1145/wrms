package com.cfrms.api.core.idempotency;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.lifecycle.LifecycleActor;
import com.cfrms.api.core.lifecycle.LifecycleCommands;
import com.cfrms.api.core.lifecycle.ReportGroupSnapshot;

@Service
class IdempotencyProbeUseCase {

	static final String COMMAND_NAME = "PROBE_CREATE_GROUP";

	private final IdempotencyService idempotencyService;
	private final LifecycleCommands lifecycleCommands;

	IdempotencyProbeUseCase(IdempotencyService idempotencyService, LifecycleCommands lifecycleCommands) {
		this.idempotencyService = idempotencyService;
		this.lifecycleCommands = lifecycleCommands;
	}

	@Transactional
	public ProbeResult execute(UUID accountId, String idempotencyKey, ProbeRequest request) {
		IdempotencyOutcome outcome = idempotencyService.claim(accountId, COMMAND_NAME, idempotencyKey, request);
		if (outcome instanceof IdempotencyOutcome.Replayed(UUID resourceId)) {
			return new ProbeResult(resourceId, true);
		}
		UUID claimId = ((IdempotencyOutcome.Claimed) outcome).claimId();

		ReportGroupSnapshot created = lifecycleCommands.createSampleGroup(
			LifecycleActor.user(accountId, "RESIDENT"),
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
