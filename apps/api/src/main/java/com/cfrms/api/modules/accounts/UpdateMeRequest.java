package com.cfrms.api.modules.accounts;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonSetter;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Self-service profile update payload for {@code PATCH /api/v1/me} (Story 1.7).
 * <p>
 * Implemented as a class with {@link JsonSetter} presence flags so omitted optional
 * properties preserve existing database values while explicit {@code null} clears them
 * for staff roles and fails validation for {@code RESIDENT}. Unknown properties are
 * rejected globally with {@code 400 MALFORMED_REQUEST}.
 */
@Schema(name = "UpdateMeRequest", description = "Self-service profile update payload")
public final class UpdateMeRequest {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minLength = 1, maxLength = 120, description = "Display full name")
	private String fullName;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, minimum = "1900", description = "Year of birth (staff only; rejected for RESIDENT)")
	private Integer yearOfBirth;
	private boolean yearOfBirthPresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, description = "Date of birth in YYYY-MM-DD format (staff only; rejected for RESIDENT)")
	private LocalDate dateOfBirth;
	private boolean dateOfBirthPresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 20, description = "Contact phone number (staff only; rejected for RESIDENT)")
	private String phone;
	private boolean phonePresent;

	@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true, maxLength = 254, description = "Contact email address (staff only; rejected for RESIDENT)")
	private String email;
	private boolean emailPresent;

	public UpdateMeRequest() {
	}

	public UpdateMeRequest(String fullName, Integer yearOfBirth, String phone, String email) {
		this.fullName = fullName;
		this.yearOfBirth = yearOfBirth;
		this.yearOfBirthPresent = true;
		this.phone = phone;
		this.phonePresent = true;
		this.email = email;
		this.emailPresent = true;
	}

	public UpdateMeRequest(String fullName, LocalDate dateOfBirth, Integer yearOfBirth, String phone, String email) {
		this.fullName = fullName;
		this.dateOfBirth = dateOfBirth;
		this.dateOfBirthPresent = true;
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
		return req;
	}

	static UpdateMeRequest withDateOfBirth(String fullName, LocalDate dateOfBirth, String phone, String email) {
		UpdateMeRequest req = new UpdateMeRequest();
		req.fullName = fullName;
		req.dateOfBirth = dateOfBirth;
		req.dateOfBirthPresent = true;
		req.phone = phone;
		req.phonePresent = true;
		req.email = email;
		req.emailPresent = true;
		return req;
	}

	public String getFullName() {
		return fullName;
	}

	@JsonSetter("fullName")
	public void setFullName(String fullName) {
		this.fullName = fullName;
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

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	@JsonSetter("dateOfBirth")
	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
		this.dateOfBirthPresent = true;
	}

	boolean hasDateOfBirth() {
		return dateOfBirthPresent;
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
		return "UpdateMeRequest[fullName=[REDACTED], dateOfBirth="
			+ (!dateOfBirthPresent ? "<omitted>" : (dateOfBirth == null ? "null" : "[REDACTED]"))
			+ ", yearOfBirth="
			+ (!yearOfBirthPresent ? "<omitted>" : (yearOfBirth == null ? "null" : "[REDACTED]"))
			+ ", phone=" + (!phonePresent ? "<omitted>" : (phone == null ? "null" : "[REDACTED]"))
			+ ", email=" + (!emailPresent ? "<omitted>" : (email == null ? "null" : "[REDACTED]")) + "]";
	}
}
