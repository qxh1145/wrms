package com.cfrms.api.modules.accounts;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSetter;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Self-service profile update payload for {@code PATCH /api/v1/me} (Story 1.7).
 * <p>
 * Implemented as a class with {@link JsonSetter} presence flags so omitted
 * properties preserve existing database values while explicit {@code null} clears optional
 * fields for staff roles and fails validation for {@code fullName} (and for staff-only
 * fields when sent by {@code RESIDENT}). Unknown properties are rejected globally with
 * {@code 400 MALFORMED_REQUEST}.
 */
@Schema(name = "UpdateMeRequest", description = "Self-service profile update payload")
public final class UpdateMeRequest {

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, minLength = 1, maxLength = 120, description = "Display full name")
	private String fullName;
	private boolean fullNamePresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, minimum = "1900", description = "Year of birth (staff only; rejected for RESIDENT)")
	private Integer yearOfBirth;
	private boolean yearOfBirthPresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 20, description = "Contact phone number (staff only; rejected for RESIDENT)")
	private String phone;
	private boolean phonePresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 254, description = "Contact email address (staff only; rejected for RESIDENT)")
	private String email;
	private boolean emailPresent;

	@JsonCreator
	public UpdateMeRequest() {
	}

	public UpdateMeRequest(String fullName, Integer yearOfBirth, String phone, String email) {
		this.fullName = fullName;
		this.fullNamePresent = true;
		this.yearOfBirth = yearOfBirth;
		this.yearOfBirthPresent = true;
		this.phone = phone;
		this.phonePresent = true;
		this.email = email;
		this.emailPresent = true;
	}

	static UpdateMeRequest withFullNameOnly(String fullName) {
		UpdateMeRequest req = new UpdateMeRequest();
		req.fullName = fullName;
		req.fullNamePresent = true;
		return req;
	}

	public String getFullName() {
		return fullName;
	}

	@JsonSetter("fullName")
	public void setFullName(String fullName) {
		this.fullName = fullName;
		this.fullNamePresent = true;
	}

	boolean hasFullName() {
		return fullNamePresent;
	}

	public Integer getYearOfBirth() {
		return yearOfBirth;
	}

	@JsonSetter("yearOfBirth")
	public void setYearOfBirth(Integer yearOfBirth) {
		this.yearOfBirth = yearOfBirth;
		this.yearOfBirthPresent = true;
	}

	boolean hasYearOfBirth() {
		return yearOfBirthPresent;
	}

	public String getPhone() {
		return phone;
	}

	@JsonSetter("phone")
	public void setPhone(String phone) {
		this.phone = phone;
		this.phonePresent = true;
	}

	boolean hasPhone() {
		return phonePresent;
	}

	public String getEmail() {
		return email;
	}

	@JsonSetter("email")
	public void setEmail(String email) {
		this.email = email;
		this.emailPresent = true;
	}

	boolean hasEmail() {
		return emailPresent;
	}

	@Override
	public String toString() {
		return "UpdateMeRequest[fullName="
			+ (!fullNamePresent ? "<omitted>" : (fullName == null ? "null" : "[REDACTED]"))
			+ ", yearOfBirth=" + (!yearOfBirthPresent ? "<omitted>" : (yearOfBirth == null ? "null" : "[REDACTED]"))
			+ ", phone=" + (!phonePresent ? "<omitted>" : (phone == null ? "null" : "[REDACTED]"))
			+ ", email=" + (!emailPresent ? "<omitted>" : (email == null ? "null" : "[REDACTED]")) + "]";
	}
}
