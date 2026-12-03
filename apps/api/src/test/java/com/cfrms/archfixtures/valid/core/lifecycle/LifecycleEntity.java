package com.cfrms.archfixtures.valid.core.lifecycle;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.repository.Repository;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class LifecycleEntity {

	@Id
	private UUID id;

	private Instant createdAt;
}

interface LifecycleRepository extends Repository<LifecycleEntity, UUID> {
}

class LifecycleService {

	private final LifecycleRepository repository;

	LifecycleService(LifecycleRepository repository) {
		this.repository = repository;
	}

	LifecycleEntity touch(LifecycleEntity entity) {
		return entity;
	}
}
