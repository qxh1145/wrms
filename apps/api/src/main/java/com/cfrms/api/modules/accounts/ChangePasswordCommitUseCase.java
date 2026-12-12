package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Short transactional second half of {@link ChangePasswordUseCase} (Story 1.3). Locks the
 * credential row ({@code SELECT ... FOR UPDATE}) only after Argon2id verification/encoding has
 * completed outside any database transaction, preventing connection-pool starvation and concurrent
 * current-password brute-forcing.
 */
@Service
public class ChangePasswordCommitUseCase {

	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final Clock clock;

	ChangePasswordCommitUseCase(
		CredentialService credentialService,
		SessionService sessionService,
		Clock clock
	) {
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.clock = clock;
	}

	@Transactional
	public ChangePasswordUseCase.Outcome recordFailedCurrentPassword(
		UUID userId,
		String verifiedPasswordHash,
		List<ApiErrorField> fields
	) {
		CredentialSnapshot credential = loadCredentialForUpdate(userId);
		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			return new ChangePasswordUseCase.Outcome.Locked();
		}
		if (!credential.passwordHash().equals(verifiedPasswordHash)) {
			return new ChangePasswordUseCase.Outcome.Rejected(fields);
		}
		credentialService.recordFailedAttemptAtomic(
			userId,
			WebLoginUseCase.MAX_FAILED_ATTEMPTS,
			WebLoginUseCase.LOCKOUT_DURATION
		);
		return new ChangePasswordUseCase.Outcome.Rejected(fields);
	}

	@Transactional
	public ChangePasswordUseCase.Outcome commitPasswordChange(
		AuthenticatedActor actor,
		String verifiedPasswordHash,
		String newPasswordHash
	) {
		CredentialSnapshot credential = loadCredentialForUpdate(actor.userId());
		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			return new ChangePasswordUseCase.Outcome.Locked();
		}
		if (!credential.passwordHash().equals(verifiedPasswordHash)) {
			return new ChangePasswordUseCase.Outcome.Rejected(
				List.of(new ApiErrorField("currentPassword", "Mật khẩu hiện tại không đúng."))
			);
		}

		sessionService.requireSessionExists(actor.sessionId());
		credentialService.updatePasswordHashAndClearMustChange(actor.userId(), newPasswordHash);
		sessionService.revokeOtherSessions(actor.userId(), actor.sessionId());
		String newRawToken = actor.clientType() == ClientType.WEB
			? sessionService.rotateSessionToken(actor.sessionId())
			: null;
		return new ChangePasswordUseCase.Outcome.Changed(newRawToken);
	}

	private CredentialSnapshot loadCredentialForUpdate(UUID userId) {
		Optional<CredentialSnapshot> maybeCredential = credentialService.findCredentialForUpdate(userId);
		return maybeCredential.orElseThrow(() -> new BusinessException(
			ApiErrorCode.FORBIDDEN,
			"Tài khoản này không sử dụng mật khẩu."
		));
	}
}
