package com.cfrms.api.modules.submission;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface ConsentRepository extends JpaRepository<ConsentEntity, UUID> {

	Optional<ConsentEntity> findByUserIdAndVersion(UUID userId, int version);

	boolean existsByUserIdAndVersion(UUID userId, int version);
}
