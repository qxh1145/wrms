package com.cfrms.api.modules.accounts;

import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;

/**
 * Local-only use case that ensures a synthetic user exists for the requested role and issues
 * a real server-side session (AD-5, Story 0.7). Does not emit ACCOUNT history events.
 */
@Service
@Profile("local")
public class DevSessionUseCase {

	private final UserRepository userRepository;
	private final SessionService sessionService;

	DevSessionUseCase(UserRepository userRepository, SessionService sessionService) {
		this.userRepository = userRepository;
		this.sessionService = sessionService;
	}

	@Transactional
	public IssuedDevSession issue(DevSessionRequest request) {
		Role role = request.role();
		ClientType targetClient = request.clientType() != null ? request.clientType() : role.expectedClientType();

		// Verify platform before creating or modifying user state.
		sessionService.verifyPlatform(role, targetClient);

		UserEntity user = userRepository.findFirstByRoleAndLockedAtIsNull(role)
			.orElseGet(() -> createDevUser(role));

		CreatedSession created = sessionService.createSession(user.getId(), user.getRole(), targetClient);
		return new IssuedDevSession(user.getId(), user.getRole(), created);
	}

	private UserEntity createDevUser(Role role) {
		UUID id = UUID.randomUUID();
		String zaloId = role == Role.RESIDENT ? "dev-resident-" + id : null;
		UserEntity user = new UserEntity(id, role, null, zaloId);
		return userRepository.save(user);
	}

	record IssuedDevSession(UUID userId, Role role, CreatedSession createdSession) {
	}
}
