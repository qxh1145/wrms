package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Validates current and new passwords, hashes the new password with Argon2id, clears
 * {@code must_change_password}, and revokes all other sessions of the user while keeping the
 * current session active (Story 1.3).
 */
@Service
public class ChangePasswordUseCase {

	static final int MIN_PASSWORD_LENGTH = 8;

	private final CredentialService credentialService;
	private final SessionService sessionService;

	ChangePasswordUseCase(CredentialService credentialService, SessionService sessionService) {
		this.credentialService = credentialService;
		this.sessionService = sessionService;
	}

	@Transactional
	public void changePassword(AuthenticatedActor actor, ChangePasswordRequest request) {
		CredentialSnapshot credential = credentialService.findCredential(actor.userId())
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.FORBIDDEN,
				"Tài khoản này không sử dụng mật khẩu."
			));

		List<ApiErrorField> fields = new ArrayList<>();
		if (!credentialService.matchesPassword(request.currentPassword(), credential.passwordHash())) {
			fields.add(new ApiErrorField("currentPassword", "Mật khẩu hiện tại không đúng."));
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
			throw new BusinessException(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
		}

		credentialService.updatePasswordAndClearMustChange(actor.userId(), request.newPassword());
		sessionService.revokeOtherSessions(actor.userId(), actor.sessionId());
	}
}
