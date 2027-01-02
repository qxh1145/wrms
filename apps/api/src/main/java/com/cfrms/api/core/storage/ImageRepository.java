package com.cfrms.api.core.storage;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface ImageRepository extends JpaRepository<ImageEntity, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT i FROM ImageEntity i WHERE i.id = :id")
	Optional<ImageEntity> findByIdForUpdate(@Param("id") UUID id);

	long countByUploaderIdAndReceivedAtGreaterThanEqual(UUID uploaderId, Instant since);

	@Query("SELECT COALESCE(SUM(i.sizeBytes), 0) FROM ImageEntity i WHERE i.uploaderId = :uploaderId AND i.receivedAt >= :since")
	long sumSizeBytesByUploaderIdAndReceivedAtGreaterThanEqual(
			@Param("uploaderId") UUID uploaderId,
			@Param("since") Instant since);
}
