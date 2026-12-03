package com.cfrms.api.core.lifecycle;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

/**
 * Package-private repository for {@link ReportGroupEntity}. All lifecycle reads must go
 * through {@link #findAllByIdInOrderByIdAscForUpdate(Collection)} via {@code lockGroups} (AD-7 rule 3).
 */
interface ReportGroupRepository extends JpaRepository<ReportGroupEntity, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select g from ReportGroupEntity g where g.id in :ids order by g.id asc")
	List<ReportGroupEntity> findAllByIdInOrderByIdAscForUpdate(@Param("ids") Collection<UUID> ids);
}
