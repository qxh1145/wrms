package com.cfrms.api.modules.accounts;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cfrms.api.core.auth.Role;

interface UserRepository extends JpaRepository<UserEntity, UUID> {

	Optional<UserEntity> findFirstByRoleAndLockedAtIsNull(Role role);

	boolean existsByRole(Role role);

	boolean existsByUsernameIgnoreCase(String username);

	Optional<UserEntity> findByUsernameIgnoreCase(String username);
}
