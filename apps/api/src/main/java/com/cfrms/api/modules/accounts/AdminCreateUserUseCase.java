package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Validates staff account creation input, hashes the initial password with Argon2id
 * <strong>outside</strong> any database transaction, and delegates atomic persistence to
 * {@link AdminCreateUserCommitUseCase} (Story 1.4).
 */
@Service
public class AdminCreateUserUseCase {

	private static final String USERNAME_UNIQUE_INDEX = "uq_user_username_lower";

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final AdminCreateUserCommitUseCase commitUseCase;

	AdminCreateUserUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		AdminCreateUserCommitUseCase commitUseCase
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.commitUseCase = commitUseCase;
	}

	public AdminUserResponse createUser(AuthenticatedActor actor, AdminCreateUserRequest request) {
		List<ApiErrorField> errors = new ArrayList<>();

		String username = AdminUserSupport.validateUsername(request.username(), errors);
		String fullName = AdminUserSupport.validateFullName(request.fullName(), errors);

		Role role = request.role();
		if (role == null) {
			errors.add(new ApiErrorField("role", "Vui lòng chọn vai trò."));
		}
		else if (role == Role.RESIDENT) {
			errors.add(new ApiErrorField("role", "Không thể tạo tài khoản Người dân từ màn hình quản trị."));
		}

		if (role != Role.RESIDENT) {
			AdminUserSupport.validateUnitAssignment(role, request.unitId(), unitLookupReader, errors, false);
		}

		String initialPassword = request.initialPassword();
		if (initialPassword == null || initialPassword.isBlank()) {
			errors.add(new ApiErrorField("initialPassword", "Vui lòng nhập mật khẩu ban đầu."));
		}
		else if (AdminUserSupport.containsNulByte(initialPassword)) {
			errors.add(new ApiErrorField("initialPassword", "Mật khẩu ban đầu chứa ký tự không hợp lệ."));
		}
		else if (initialPassword.length() < ChangePasswordUseCase.MIN_PASSWORD_LENGTH) {
			errors.add(new ApiErrorField(
				"initialPassword",
				"Mật khẩu ban đầu phải có tối thiểu " + ChangePasswordUseCase.MIN_PASSWORD_LENGTH + " ký tự."
			));
		}
		else if (initialPassword.length() > AdminUserSupport.MAX_PASSWORD_LENGTH) {
			errors.add(new ApiErrorField(
				"initialPassword",
				"Mật khẩu ban đầu tối đa " + AdminUserSupport.MAX_PASSWORD_LENGTH + " ký tự."
			));
		}

		AdminUserSupport.throwIfInvalid(errors);

		if (userRepository.existsByUsernameIgnoreCase(username)) {
			throw new BusinessException(
				ApiErrorCode.ALREADY_EXISTS,
				"Tên đăng nhập đã tồn tại.",
				List.of(new ApiErrorField("username", "Tên đăng nhập đã tồn tại."))
			);
		}

		String encodedHash = credentialService.encodePassword(initialPassword);
		try {
			return commitUseCase.commitCreate(
				actor.userId(),
				username,
				fullName,
				role,
				request.unitId(),
				encodedHash
			);
		}
		catch (DataIntegrityViolationException ex) {
			if (AdminUserSupport.hasConstraintMatch(ex, USERNAME_UNIQUE_INDEX)) {
				throw new BusinessException(
					ApiErrorCode.ALREADY_EXISTS,
					"Tên đăng nhập đã tồn tại.",
					List.of(new ApiErrorField("username", "Tên đăng nhập đã tồn tại."))
				);
			}
			AdminUserSupport.translateUnitFkAndRethrow(ex);
			throw ex;
		}
	}
}
