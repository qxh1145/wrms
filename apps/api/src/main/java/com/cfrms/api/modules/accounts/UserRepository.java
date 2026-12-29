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

	@Query("SELECT u.role FROM UserEntity u WHERE u.id = :id")
	Optional<Role> findRoleById(@Param("id") UUID id);

	long countByRoleAndLockedAtIsNull(Role role);

	@Query(
		value = "SELECT 1 FROM (SELECT pg_advisory_xact_lock(hashtext('cfrms:accounts:admin-lock'))) AS lock_acquired",
		nativeQuery = true
	)
	Integer acquireAdminLockGuard();

	Optional<UserEntity> findByZaloId(String zaloId);
}
