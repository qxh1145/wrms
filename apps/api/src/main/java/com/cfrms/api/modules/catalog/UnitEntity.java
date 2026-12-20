package com.cfrms.api.modules.catalog;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unit")
class UnitEntity {

	@Id
	private UUID id;

	@Column(name = "code", nullable = false, unique = true)
	private String code;

	@Column(name = "name", nullable = false)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "unit_type", nullable = false)
	private UnitType unitType;

	@Enumerated(EnumType.STRING)
	@Column(name = "mode", nullable = false)
	private UnitMode mode;

	@Column(name = "hidden_at")
	private Instant hiddenAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected UnitEntity() {
	}

	UnitEntity(UUID id, String code, String name, UnitType unitType, UnitMode mode, Instant now) {
		this.id = id;
		this.code = code;
		this.name = name;
		this.unitType = unitType;
		this.mode = mode;
		this.createdAt = now;
		this.updatedAt = now;
	}

	UUID getId() {
		return id;
	}

	String getCode() {
		return code;
	}

	String getName() {
		return name;
	}

	UnitType getUnitType() {
		return unitType;
	}

	UnitMode getMode() {
		return mode;
	}

	Instant getHiddenAt() {
		return hiddenAt;
	}

	void update(String name, UnitType unitType, UnitMode mode, Instant updatedAt) {
		this.name = name;
		this.unitType = unitType;
		this.mode = mode;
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
