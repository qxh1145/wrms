package com.cfrms.api.modules.accounts;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

/**
 * Conditional first-registration write for Story 1.9. Graph calls stay outside this transaction.
 */
@Service
public class ResidentPhoneCommitUseCase {

	private final JdbcClient jdbcClient;
	private final UserRepository userRepository;

	ResidentPhoneCommitUseCase(JdbcClient jdbcClient, UserRepository userRepository) {
		this.jdbcClient = jdbcClient;
		this.userRepository = userRepository;
	}

	@Transactional
	public ResidentPhoneResponse registerIfUnregistered(UUID userId, String normalizedPhone, boolean phoneVerified) {
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
		List<ResidentPhoneResponse> updated = jdbcClient.sql("""
			UPDATE "user"
			   SET phone = :phone, phone_verified = :verified, registered_at = :now
			 WHERE id = :id AND role = 'RESIDENT' AND registered_at IS NULL
			RETURNING phone, phone_verified, registered_at
			""")
			.param("phone", normalizedPhone)
			.param("verified", phoneVerified)
			.param("now", now)
			.param("id", userId)
			.query((rs, rowNum) -> new ResidentPhoneResponse(
				rs.getString("phone"),
				rs.getBoolean("phone_verified"),
				rs.getObject("registered_at", OffsetDateTime.class).toInstant()
			))
			.list();

		if (!updated.isEmpty()) {
			return updated.getFirst();
		}

		UserEntity user = userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));
		if (user.getRole() != Role.RESIDENT) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		if (user.getRegisteredAt() != null && user.getPhone() != null) {
			return new ResidentPhoneResponse(user.getPhone(), user.isPhoneVerified(), user.getRegisteredAt());
		}
		throw new BusinessException(ApiErrorCode.INTERNAL_ERROR, ApiErrorMessages.INTERNAL_ERROR);
	}

	@Transactional(readOnly = true)
	public UserEntity requireResident(UUID userId) {
		UserEntity user = userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));
		if (user.getRole() != Role.RESIDENT) {
			throw new BusinessException(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
		}
		return user;
	}

	static ResidentPhoneResponse snapshot(UserEntity user) {
		Instant registeredAt = user.getRegisteredAt();
		return new ResidentPhoneResponse(user.getPhone(), user.isPhoneVerified(), registeredAt);
	}
}
