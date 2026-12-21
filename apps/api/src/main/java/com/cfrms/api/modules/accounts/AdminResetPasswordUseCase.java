package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Validates the replacement password, checks staff account existence, hashes with Argon2id
 * <strong>outside</strong> any database transaction, and delegates atomic persistence to
 * {@link AdminResetPasswordCommitUseCase} (Story 1.5).
 */
@Service
public class AdminResetPasswordUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final AdminResetPasswordCommitUseCase commitUseCase;

	AdminResetPasswordUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		AdminResetPasswordCommitUseCase commitUseCase
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.commitUseCase = commitUseCase;
	}

	public AdminUserResponse resetPassword(
		AuthenticatedActor actor,
		UUID userId,
		AdminResetPasswordRequest request
	) {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(userId, "userId");
		Objects.requireNonNull(request, "request");

		if (actor.userId().equals(userId)) {
			throw new BusinessException(
				ApiErrorCode.CONFLICT,
				"Không thể tự đặt lại mật khẩu của chính mình. Vui lòng dùng chức năng đổi mật khẩu."
			);
		}

		List<ApiErrorField> errors = new ArrayList<>();
		String newPassword = request.newPassword();
		if (newPassword == null || newPassword.isBlank()) {
			errors.add(new ApiErrorField("newPassword", "Vui lòng nhập mật khẩu mới."));
		}
		else if (AdminUserSupport.containsNulByte(newPassword)) {
			errors.add(new ApiErrorField("newPassword", "Mật khẩu mới chứa ký tự không hợp lệ."));
		}
		else if (newPassword.length() < ChangePasswordUseCase.MIN_PASSWORD_LENGTH) {
			errors.add(new ApiErrorField(
				"newPassword",
				"Mật khẩu mới phải có tối thiểu " + ChangePasswordUseCase.MIN_PASSWORD_LENGTH + " ký tự."
			));
		}
		else if (newPassword.length() > AdminUserSupport.MAX_PASSWORD_LENGTH) {
			errors.add(new ApiErrorField(
				"newPassword",
				"Mật khẩu mới tối đa " + AdminUserSupport.MAX_PASSWORD_LENGTH + " ký tự."
			));
		}
		AdminUserSupport.throwIfInvalid(errors);

		userRepository.findById(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));

		String encodedHash = credentialService.encodePassword(newPassword);
		return commitUseCase.commitResetPassword(actor, userId, encodedHash);
	}
}
