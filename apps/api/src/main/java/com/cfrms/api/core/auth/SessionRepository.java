package com.cfrms.api.core.auth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface SessionRepository extends JpaRepository<SessionEntity, UUID> {

	Optional<SessionEntity> findByTokenHash(String tokenHash);

	void deleteByUserId(UUID userId);
}
