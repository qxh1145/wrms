package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

/**
 * Atomically persists a newly created staff user, credential, and {@code ACCOUNT_CREATED} history
 * event once password hashing has finished outside the transaction (Story 1.4).
 */
@Service
class AdminCreateUserCommitUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final HistoryService historyService;

	AdminCreateUserCommitUseCase(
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
	public AdminUserResponse commitCreate(
		UUID actorUserId,
		String username,
		String fullName,
		Role role,
		UUID unitId,
		String encodedPasswordHash
	) {
		if (userRepository.existsByUsernameIgnoreCase(username)) {
			throw new BusinessException(
				ApiErrorCode.ALREADY_EXISTS,
				"Tên đăng nhập đã tồn tại.",
				List.of(new ApiErrorField("username", "Tên đăng nhập đã tồn tại."))
			);
		}

		List<ApiErrorField> unitErrors = new ArrayList<>();
		StaffUnitLookupReader.UnitInfo unit = AdminUserSupport.validateUnitAssignment(
			role,
			unitId,
			unitLookupReader,
			unitErrors,
			true
		);
		AdminUserSupport.throwIfInvalid(unitErrors);

		UUID newUserId = UUID.randomUUID();
		UserEntity entity = new UserEntity(
			newUserId,
			role,
			null,
			null,
			username,
			fullName,
			unit == null ? null : unit.id()
		);
		userRepository.saveAndFlush(entity);
		credentialService.createPasswordCredentialWithHash(newUserId, encodedPasswordHash, true);
		historyService.recordAccount(
			HistoryActor.user(actorUserId),
			new HistoryEventPayload.AccountCreatedPayload(
				newUserId,
				username,
				role.name(),
				unit == null ? null : unit.id(),
				true
			)
		);

		return AdminUserSupport.toResponse(entity, unit, true);
	}
}
