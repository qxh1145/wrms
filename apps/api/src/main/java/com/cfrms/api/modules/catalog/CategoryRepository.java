package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface CategoryRepository extends JpaRepository<CategoryEntity, UUID> {

	List<CategoryEntity> findAllByHiddenAtIsNullOrderByCodeAsc();

	List<CategoryEntity> findAllByOrderByCodeAsc();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT c FROM CategoryEntity c WHERE c.id = :id")
	Optional<CategoryEntity> findByIdForUpdate(@Param("id") UUID id);
}
