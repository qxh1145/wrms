package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Updates editable profile attributes ({@code fullName} and, for {@code TASK_ASSIGNEE},
 * {@code unitId}) of an existing staff account under a pessimistic row lock (Story 1.4).
 */
@Service
public class AdminUpdateUserUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;

	AdminUpdateUserUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
	}

	@Transactional
	public AdminUserResponse updateUser(UUID userId, AdminUpdateUserRequest request) {
		UserEntity user = userRepository.findByIdForUpdate(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));

		List<ApiErrorField> errors = new ArrayList<>();
		String fullName = AdminUserSupport.validateFullName(request.fullName(), errors);
		StaffUnitLookupReader.UnitInfo unit = AdminUserSupport.validateUnitAssignment(
			user.getRole(),
			request.unitId(),
			unitLookupReader,
			errors,
			true
		);
		AdminUserSupport.throwIfInvalid(errors);

		user.updateStaffProfile(fullName, unit == null ? null : unit.id());
		userRepository.saveAndFlush(user);

		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);

		return AdminUserSupport.toResponse(user, unit, mustChangePassword);
	}
}
