package com.cfrms.api.core.auth;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SessionRepository extends JpaRepository<SessionEntity, UUID> {

	Optional<SessionEntity> findByTokenHash(String tokenHash);

	void deleteByUserId(UUID userId);

	@Modifying
	@Query("DELETE FROM SessionEntity s WHERE s.userId = :userId AND s.id <> :keepSessionId")
	int deleteOtherSessionsForUser(@Param("userId") UUID userId, @Param("keepSessionId") UUID keepSessionId);

	@Modifying
	@Query("DELETE FROM SessionEntity s WHERE s.expiresAt <= :now OR s.maxExpiresAt <= :now")
	int deleteExpiredSessions(@Param("now") Instant now);
}
