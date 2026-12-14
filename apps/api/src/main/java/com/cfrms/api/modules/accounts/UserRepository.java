package com.cfrms.api.modules.accounts;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cfrms.api.core.auth.Role;

import jakarta.persistence.LockModeType;

interface UserRepository extends JpaRepository<UserEntity, UUID>, JpaSpecificationExecutor<UserEntity> {

	Optional<UserEntity> findFirstByRoleAndLockedAtIsNull(Role role);

	boolean existsByRole(Role role);

	boolean existsByUsernameIgnoreCase(String username);

	Optional<UserEntity> findByUsernameIgnoreCase(String username);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT u FROM UserEntity u WHERE u.id = :id")
	Optional<UserEntity> findByIdForUpdate(@Param("id") UUID id);

	Optional<UserEntity> findByZaloId(String zaloId);
}
