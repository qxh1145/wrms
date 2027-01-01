package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Validates current and new passwords, hashes the new password with Argon2id
 * <strong>outside</strong> any database transaction, and delegates serialized persistence,
 * lockout accounting, other-session revocation, and web session token rotation to
 * {@link ChangePasswordCommitUseCase} (Story 1.3).
 */
@Service
public class ChangePasswordUseCase {

	static final int MIN_PASSWORD_LENGTH = 8;

	private final CredentialService credentialService;
	private final ChangePasswordCommitUseCase commitUseCase;
	private final Clock clock;

	ChangePasswordUseCase(
		CredentialService credentialService,
		ChangePasswordCommitUseCase commitUseCase,
		Clock clock
	) {
		this.credentialService = credentialService;
		this.commitUseCase = commitUseCase;
		this.clock = clock;
	}

	public Outcome changePassword(AuthenticatedActor actor, ChangePasswordRequest request) {
		CredentialSnapshot credential = credentialService.findCredential(actor.userId())
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.FORBIDDEN,
				"Tài khoản này không sử dụng mật khẩu."
			));

		Instant now = Instant.now(clock);
		if (credential.lockedUntil() != null && credential.lockedUntil().isAfter(now)) {
			return new Outcome.Locked();
		}

		List<ApiErrorField> fields = new ArrayList<>();
		boolean currentMatches = credentialService.matchesPassword(
			request.currentPassword(),
			credential.passwordHash()
		);
		if (!currentMatches) {
			fields.add(new ApiErrorField("currentPassword", "Mật khẩu hiện tại không đúng."));
		}
		if (request.newPassword().codePointCount(0, request.newPassword().length()) < MIN_PASSWORD_LENGTH) {
			fields.add(new ApiErrorField(
				"newPassword",
				"Mật khẩu mới phải có tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự."
			));
		}
		else if (request.newPassword().equals(request.currentPassword())) {
			fields.add(new ApiErrorField("newPassword", "Mật khẩu mới phải khác mật khẩu hiện tại."));
		}

		if (!fields.isEmpty()) {
			if (!currentMatches) {
				return commitUseCase.recordFailedCurrentPassword(
					actor.userId(),
					credential.passwordHash(),
					fields
				);
			}
			return new Outcome.Rejected(fields);
		}

		String newPasswordHash = credentialService.encodePassword(request.newPassword());
		return commitUseCase.commitPasswordChange(actor, credential.passwordHash(), newPasswordHash);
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
