package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface DomainRepository extends JpaRepository<DomainEntity, UUID> {

	List<DomainEntity> findAllByHiddenAtIsNullOrderByCodeAsc();

	List<DomainEntity> findAllByOrderByCodeAsc();

	boolean existsByCode(String code);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT d FROM DomainEntity d WHERE d.id = :id")
	Optional<DomainEntity> findByIdForUpdate(@Param("id") UUID id);
}
