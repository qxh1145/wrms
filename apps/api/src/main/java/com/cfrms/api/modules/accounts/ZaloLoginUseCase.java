package com.cfrms.api.modules.accounts;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.integrations.zalo.ZaloGraphClient;
import com.cfrms.api.integrations.zalo.ZaloIdentityResult;

/**
 * Orchestrates silent Zalo Mini App authentication (Story 1.8 / FR-1, AD-5, AD-6).
 * <p>
 * Verifies the SDK user access token with Zalo Graph strictly outside any database
 * transaction so no connection is held during external HTTP calls, then delegates
 * idempotent resident provisioning and session creation to {@link ZaloLoginCommitUseCase}.
 */
@Service
public class ZaloLoginUseCase {

	private final ZaloGraphClient zaloGraphClient;
	private final ZaloLoginCommitUseCase commitUseCase;

	ZaloLoginUseCase(ZaloGraphClient zaloGraphClient, ZaloLoginCommitUseCase commitUseCase) {
		this.zaloGraphClient = zaloGraphClient;
		this.commitUseCase = commitUseCase;
	}

	public Outcome authenticate(ZaloLoginRequest request) {
		ZaloIdentityResult result = zaloGraphClient.fetchUserId(request.accessToken());
		return switch (result) {
			case ZaloIdentityResult.Verified verified -> commitUseCase.findOrCreateResidentAndIssueSession(verified.zaloId());
			case ZaloIdentityResult.InvalidToken ignored -> new Outcome.InvalidToken();
			case ZaloIdentityResult.Unavailable ignored -> new Outcome.Unavailable();
		};
	}

	sealed interface Outcome {

		record Authenticated(ZaloLoginResponse response) implements Outcome {
		}

		record InvalidToken() implements Outcome {
		}

		record Unavailable() implements Outcome {
		}

		record AccountLocked() implements Outcome {
		}

		record WrongPlatform(ClientType expectedClient) implements Outcome {
		}
	}
}
