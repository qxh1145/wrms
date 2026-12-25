package com.cfrms.api.core.notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface DeviceTokenRepository extends JpaRepository<DeviceTokenEntity, UUID> {

	Optional<DeviceTokenEntity> findByToken(String token);

	List<DeviceTokenEntity> findAllByUserIdOrderByUpdatedAtDesc(UUID userId);

	long deleteByToken(String token);

	long deleteByTokenAndUserId(String token, UUID userId);

	long deleteByUserId(UUID userId);
}
