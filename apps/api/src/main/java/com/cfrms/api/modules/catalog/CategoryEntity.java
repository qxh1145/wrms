package com.cfrms.api.modules.catalog;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "category")
class CategoryEntity {

	@Id
	private UUID id;

	@Column(name = "domain_id", nullable = false)
	private UUID domainId;

	@Column(name = "code", nullable = false, unique = true)
	private String code;

	@Column(name = "name", nullable = false)
	private String name;

	@Column(name = "hidden_at")
	private Instant hiddenAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected CategoryEntity() {
	}

	CategoryEntity(UUID id, UUID domainId, String code, String name, Instant now) {
		this.id = id;
		this.domainId = domainId;
		this.code = code;
		this.name = name;
		this.createdAt = now;
		this.updatedAt = now;
	}

	UUID getId() {
		return id;
	}

	UUID getDomainId() {
		return domainId;
	}

	String getCode() {
		return code;
	}

	String getName() {
		return name;
	}

	Instant getHiddenAt() {
		return hiddenAt;
	}

	void rename(String name, Instant updatedAt) {
		this.name = name;
		this.updatedAt = updatedAt;
	}

	void hide(Instant hiddenAt) {
		this.hiddenAt = hiddenAt;
		this.updatedAt = hiddenAt;
	}

	void unhide(Instant updatedAt) {
		this.hiddenAt = null;
		this.updatedAt = updatedAt;
	}
}
