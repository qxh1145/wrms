package com.cfrms.api.modules.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.storage.StorageService;

/**
 * Loads the current authenticated account's profile and forced password-change flag (Story 1.3, Story 1.7).
 */
@Service
public class MeQueryUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;

	MeQueryUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
	}

	@Transactional(readOnly = true)
	public MeResponse getMe(AuthenticatedActor actor) {
		UserEntity user = userRepository.findById(actor.userId())
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return AdminUserSupport.toMeResponse(user, mustChangePassword, unitLookupReader, storageService);
	}
}
