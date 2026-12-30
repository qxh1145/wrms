package com.cfrms.api.core.settings;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

interface SettingRepository extends JpaRepository<SettingEntity, String> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT s FROM SettingEntity s WHERE s.key IN :keys ORDER BY s.key ASC")
	List<SettingEntity> findAllByKeyInForUpdate(@Param("keys") Collection<String> keys);
}
