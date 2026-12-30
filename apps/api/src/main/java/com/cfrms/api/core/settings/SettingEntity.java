package com.cfrms.api.core.settings;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Persistent configuration row in {@code setting}. Sole writer is {@code core/settings}
 * (AD-16).
 */
@Entity
@Table(name = "setting")
class SettingEntity {

	@Id
	@Column(name = "key", nullable = false, updatable = false)
	private String key;

	@Column(name = "value", nullable = false)
	private String value;

	@Enumerated(EnumType.STRING)
	@Column(name = "value_type", nullable = false)
	private SettingValueType valueType;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected SettingEntity() {
	}

	SettingEntity(String key, String value, SettingValueType valueType, Instant updatedAt) {
		this.key = Objects.requireNonNull(key, "key");
		this.value = Objects.requireNonNull(value, "value");
		this.valueType = Objects.requireNonNull(valueType, "valueType");
		this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
	}

	String getKey() {
		return key;
	}

	String getValue() {
		return value;
	}

	SettingValueType getValueType() {
		return valueType;
	}

	Instant getUpdatedAt() {
		return updatedAt;
	}

	void updateValue(String value, Instant updatedAt) {
		this.value = Objects.requireNonNull(value, "value");
		this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
	}
}
