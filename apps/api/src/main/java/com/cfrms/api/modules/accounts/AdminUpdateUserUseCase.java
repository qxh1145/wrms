package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

/**
 * Updates editable profile attributes ({@code fullName} and, for {@code TASK_ASSIGNEE},
 * {@code unitId}) of an existing staff account under a pessimistic row lock (Story 1.4).
 */
@Service
public class AdminUpdateUserUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final HistoryService historyService;

	AdminUpdateUserUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		HistoryService historyService
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.historyService = historyService;
	}

	@Transactional
	public AdminUserResponse updateUser(AuthenticatedActor actor, UUID userId, AdminUpdateUserRequest request) {
		Objects.requireNonNull(actor, "actor");
		UserEntity user = userRepository.findByIdForUpdate(userId)
			.filter(candidate -> candidate.getRole() != Role.RESIDENT)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy tài khoản cán bộ."
			));

		String previousFullName = user.getFullName();
		UUID previousUnitId = user.getUnitId();

		List<ApiErrorField> errors = new ArrayList<>();
		String fullName = AdminUserSupport.validateFullName(request.fullName(), errors);
		boolean keepingExistingUnit = user.getRole() == Role.TASK_ASSIGNEE
			&& previousUnitId != null
			&& previousUnitId.equals(request.unitId());
		StaffUnitLookupReader.UnitInfo unit = AdminUserSupport.validateUnitAssignment(
			user.getRole(),
			request.unitId(),
			unitLookupReader,
			errors,
			true,
			!keepingExistingUnit
		);
		AdminUserSupport.throwIfInvalid(errors);

		UUID newUnitId = unit == null ? null : unit.id();
		boolean changed = !Objects.equals(previousFullName, fullName)
			|| !Objects.equals(previousUnitId, newUnitId);
		if (changed) {
			user.updateStaffProfile(fullName, newUnitId);
			userRepository.saveAndFlush(user);
			historyService.recordAccount(
				HistoryActor.user(actor.userId()),
				new HistoryEventPayload.AccountUpdatedPayload(
					user.getId(),
					previousFullName,
					fullName,
					previousUnitId,
					newUnitId
				)
			);
		}

		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);

		return AdminUserSupport.toResponse(user, unit, mustChangePassword);
	}
}
