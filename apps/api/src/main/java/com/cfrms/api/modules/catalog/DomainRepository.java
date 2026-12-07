package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface DomainRepository extends JpaRepository<DomainEntity, UUID> {

	List<DomainEntity> findAllByHiddenAtIsNullOrderByCodeAsc();
}
