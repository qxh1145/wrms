package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface CredentialRepository extends JpaRepository<CredentialEntity, UUID> {

	/** Row-locks the credential ({@code SELECT ... FOR UPDATE}) to serialize concurrent login attempts. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT c FROM CredentialEntity c WHERE c.userId = :userId")
	Optional<CredentialEntity> findByUserIdForUpdate(@Param("userId") UUID userId);

	List<CredentialEntity> findAllByUserIdIn(Collection<UUID> userIds);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = """
		UPDATE credential
		SET failed_attempts = CASE
				WHEN locked_until IS NOT NULL AND locked_until <= :now THEN 1
				ELSE failed_attempts + 1
			END,
			locked_until = CASE
				WHEN locked_until IS NOT NULL AND locked_until <= :now THEN CAST(NULL AS timestamptz)
				WHEN failed_attempts + 1 >= :maxAttempts THEN :lockedUntil
				ELSE locked_until
			END,
			updated_at = :now
		WHERE user_id = :userId
		""", nativeQuery = true)
	int recordFailedAttemptAtomic(
		@Param("userId") UUID userId,
		@Param("now") Instant now,
		@Param("maxAttempts") int maxAttempts,
		@Param("lockedUntil") Instant lockedUntil
	);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = """
		UPDATE credential
		SET failed_attempts = 0,
			locked_until = CAST(NULL AS timestamptz),
			updated_at = :now
		WHERE user_id = :userId
		""", nativeQuery = true)
	int resetFailedAttempts(@Param("userId") UUID userId, @Param("now") Instant now);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = """
		UPDATE credential
		SET password_hash = :passwordHash,
			must_change_password = FALSE,
			failed_attempts = 0,
			locked_until = CAST(NULL AS timestamptz),
			updated_at = :now
		WHERE user_id = :userId
		""", nativeQuery = true)
	int updatePasswordAndClearMustChange(
		@Param("userId") UUID userId,
		@Param("passwordHash") String passwordHash,
		@Param("now") Instant now
	);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = """
		UPDATE credential
		SET password_hash = :passwordHash,
			must_change_password = TRUE,
			failed_attempts = 0,
			locked_until = CAST(NULL AS timestamptz),
			updated_at = :now
		WHERE user_id = :userId
		""", nativeQuery = true)
	int resetPasswordAndRequireChange(
		@Param("userId") UUID userId,
		@Param("passwordHash") String passwordHash,
		@Param("now") Instant now
	);
}
