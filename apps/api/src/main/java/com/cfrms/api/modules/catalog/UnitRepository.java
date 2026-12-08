package com.cfrms.api.modules.catalog;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface UnitRepository extends JpaRepository<UnitEntity, UUID> {
}
