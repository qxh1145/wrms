package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface UnitRepository extends JpaRepository<UnitEntity, UUID> {

	List<UnitEntity> findAllByHiddenAtIsNullAndModeOrderByNameAsc(UnitMode mode);
}
