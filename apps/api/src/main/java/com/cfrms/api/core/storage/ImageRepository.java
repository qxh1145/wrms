package com.cfrms.api.core.storage;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ImageRepository extends JpaRepository<ImageEntity, UUID> {

	long countByUploaderIdAndReceivedAtGreaterThanEqual(UUID uploaderId, Instant since);

	@Query("SELECT COALESCE(SUM(i.sizeBytes), 0) FROM ImageEntity i WHERE i.uploaderId = :uploaderId AND i.receivedAt >= :since")
	long sumSizeBytesByUploaderIdAndReceivedAtGreaterThanEqual(
			@Param("uploaderId") UUID uploaderId,
			@Param("since") Instant since);
}
