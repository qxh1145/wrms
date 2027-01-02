package com.cfrms.api.modules.accounts;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;

/**
 * Transactional second half of {@code POST /api/v1/auth/zalo} (Story 1.8 / FR-1, AD-5, R1).
 * Atomically inserts a new {@link Role#RESIDENT} user under {@code uq_user_zalo_id}
 * ({@code ON CONFLICT DO NOTHING}) so concurrent first-login requests for the same Zalo ID
 * converge on one user row without error, then issues a {@code mini_app} session.
 */
@Service
public class ZaloLoginCommitUseCase {

	private final JdbcClient jdbcClient;
	private final UserRepository userRepository;
	private final SessionService sessionService;

	ZaloLoginCommitUseCase(
		JdbcClient jdbcClient,
		UserRepository userRepository,
		SessionService sessionService
	) {
		this.jdbcClient = jdbcClient;
		this.userRepository = userRepository;
		this.sessionService = sessionService;
	}

	@Transactional
	public ZaloLoginUseCase.Outcome findOrCreateResidentAndIssueSession(String zaloId) {
		jdbcClient.sql("""
			INSERT INTO "user" (id, role, locked_at, zalo_id, username, full_name, phone, phone_verified, registered_at)
			VALUES (:id, 'RESIDENT', NULL, :zaloId, NULL, NULL, NULL, false, NULL)
			ON CONFLICT (zalo_id) WHERE zalo_id IS NOT NULL DO NOTHING
			""")
			.param("id", UUID.randomUUID())
			.param("zaloId", zaloId)
			.update();

		UserEntity user = userRepository.findByZaloId(zaloId)
			.orElseThrow(() -> new IllegalStateException("Expected resident user row after Zalo upsert"));

		if (user.getLockedAt() != null) {
			return new ZaloLoginUseCase.Outcome.AccountLocked();
		}
		if (user.getRole() != Role.RESIDENT) {
			return new ZaloLoginUseCase.Outcome.WrongPlatform(user.getRole().expectedClientType());
		}

		CreatedSession session = sessionService.createSession(user.getId(), Role.RESIDENT, ClientType.MINI_APP);
		MeResponse me = new MeResponse(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getRole(),
			false,
			null,
			null,
			null,
			null,
			null,
			user.getPhone(),
			null,
			null,
			user.getRegisteredAt()
		);
		return new ZaloLoginUseCase.Outcome.Authenticated(
			new ZaloLoginResponse(session.rawToken(), session.expiresAt(), me)
		);
	}
}
