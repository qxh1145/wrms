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

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
		UPDATE SessionEntity s
		SET s.lastActiveAt = :lastActiveAt, s.expiresAt = :expiresAt
		WHERE s.id = :id AND s.tokenHash = :tokenHash
		""")
	int touchIfTokenMatches(
		@Param("id") UUID id,
		@Param("tokenHash") String tokenHash,
		@Param("lastActiveAt") Instant lastActiveAt,
		@Param("expiresAt") Instant expiresAt
	);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE SessionEntity s SET s.tokenHash = :newTokenHash WHERE s.id = :id")
	int updateTokenHash(@Param("id") UUID id, @Param("newTokenHash") String newTokenHash);
}
