package com.cfrms.api.modules.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Loads the current authenticated account's profile and forced password-change flag (Story 1.3).
 */
@Service
public class MeQueryUseCase {

	private final UserRepository userRepository;
	private final CredentialService credentialService;

	MeQueryUseCase(UserRepository userRepository, CredentialService credentialService) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
	}

	@Transactional(readOnly = true)
	public MeResponse getMe(AuthenticatedActor actor) {
		UserEntity user = userRepository.findById(actor.userId())
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));
		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return new MeResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			mustChangePassword,
			user.getRegisteredAt()
		);
	}
}
