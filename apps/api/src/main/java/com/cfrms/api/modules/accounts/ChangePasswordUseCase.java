package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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
 * Validates current and new passwords, hashes the new password with Argon2id, clears
 * {@code must_change_password}, revokes all other sessions, and rotates the token of the current
 * web session (Story 1.3).
 * <p>
 * A wrong current password counts against the same lockout counter as login (an attacker holding
 * a session must not be able to guess the password without limit). The use case returns a sealed
 * {@link Outcome} instead of throwing so that increment commits.
 */
@Service
public class ChangePasswordUseCase {

	static final int MIN_PASSWORD_LENGTH = 8;

	private final CredentialService credentialService;
	private final SessionService sessionService;
	private final Clock clock;

	ChangePasswordUseCase(CredentialService credentialService, SessionService sessionService, Clock clock) {
		this.credentialService = credentialService;
		this.sessionService = sessionService;
		this.clock = clock;
	}

	@Transactional
	public Outcome changePassword(AuthenticatedActor actor, ChangePasswordRequest request) {
		CredentialSnapshot credential = credentialService.findCredentialForUpdate(actor.userId())
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.FORBIDDEN,
				"Tài khoản này không sử dụng mật khẩu."
			));

		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			return new Outcome.Locked();
		}

		List<ApiErrorField> fields = new ArrayList<>();
		if (!credentialService.matchesPassword(request.currentPassword(), credential.passwordHash())) {
			fields.add(new ApiErrorField("currentPassword", "Mật khẩu hiện tại không đúng."));
			credentialService.recordFailedAttemptAtomic(
				actor.userId(),
				WebLoginUseCase.MAX_FAILED_ATTEMPTS,
				WebLoginUseCase.LOCKOUT_DURATION
			);
		}
		if (request.newPassword().length() < MIN_PASSWORD_LENGTH) {
			fields.add(new ApiErrorField(
				"newPassword",
				"Mật khẩu mới phải có tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự."
			));
		}
		else if (request.newPassword().equals(request.currentPassword())) {
			fields.add(new ApiErrorField("newPassword", "Mật khẩu mới phải khác mật khẩu hiện tại."));
		}

		if (!fields.isEmpty()) {
			return new Outcome.Rejected(fields);
		}

		credentialService.updatePasswordAndClearMustChange(actor.userId(), request.newPassword());
		sessionService.revokeOtherSessions(actor.userId(), actor.sessionId());
		String newRawToken = actor.clientType() == ClientType.WEB
			? sessionService.rotateSessionToken(actor.sessionId())
			: null;
		return new Outcome.Changed(newRawToken);
	}

	sealed interface Outcome {

		/** {@code newRawToken} is the replacement web session token, or {@code null} for non-web clients. */
		record Changed(String newRawToken) implements Outcome {

			@Override
			public String toString() {
				return "Changed[newRawToken=[REDACTED]]";
			}
		}

		record Rejected(List<ApiErrorField> fields) implements Outcome {
		}

		record Locked() implements Outcome {
		}
	}
}
