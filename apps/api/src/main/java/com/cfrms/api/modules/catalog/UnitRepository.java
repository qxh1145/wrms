package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface UnitRepository extends JpaRepository<UnitEntity, UUID> {

	List<UnitEntity> findAllByHiddenAtIsNullAndModeOrderByNameAsc(UnitMode mode);

	boolean existsByCode(String code);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT unit FROM UnitEntity unit WHERE unit.id = :id")
	Optional<UnitEntity> findByIdForUpdate(@Param("id") UUID id);
}
