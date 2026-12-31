package com.cfrms.api.modules.accounts;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSetter;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for updating editable fields of a staff account via
 * {@code PATCH /api/v1/admin/users/{id}} (Story 1.4, Story 1.7).
 * <p>
 * Implemented as a class with a {@link JsonSetter} presence flag on {@code position}
 * so omitting {@code position} preserves the existing value while explicit {@code null}
 * clears it. Username, role, and self-service profile fields ({@code yearOfBirth},
 * {@code phone}, {@code email}, {@code avatarUrl}) are omitted and rejected with 400.
 */
@Schema(name = "AdminUpdateUserRequest", description = "Payload for editing a staff account's full name, processing unit, and position")
public final class AdminUpdateUserRequest {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 1, maxLength = 120, description = "Updated staff display full name")
	private String fullName;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Updated processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)")
	private UUID unitId;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 120, description = "Updated staff job title / position")
	private String position;
	private boolean positionPresent;

	@JsonCreator
	public AdminUpdateUserRequest() {
	}

	public AdminUpdateUserRequest(String fullName, UUID unitId) {
		this.fullName = fullName;
		this.unitId = unitId;
	}

	public AdminUpdateUserRequest(String fullName, UUID unitId, String position) {
		this.fullName = fullName;
		this.unitId = unitId;
		this.position = position;
		this.positionPresent = true;
	}

	public String getFullName() {
		return fullName;
	}

	@JsonSetter("fullName")
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public UUID getUnitId() {
		return unitId;
	}

	@JsonSetter("unitId")
	public void setUnitId(UUID unitId) {
		this.unitId = unitId;
	}

	public String getPosition() {
		return position;
	}

	@JsonSetter("position")
	public void setPosition(String position) {
		this.position = position;
		this.positionPresent = true;
	}

	boolean hasPosition() {
		return positionPresent;
	}
}
