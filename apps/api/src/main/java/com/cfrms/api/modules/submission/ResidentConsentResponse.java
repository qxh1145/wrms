package com.cfrms.api.modules.submission;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Current personal data processing consent state for the authenticated resident (Story 2.1).
 */
@Schema(name = "ResidentConsentResponse", description = "Active consent content and caller acceptance state")
public record ResidentConsentResponse(
	@Schema(description = "Active consent text version", example = "1",
		requiredMode = Schema.RequiredMode.REQUIRED)
	int version,
	@Schema(description = "Active consent content configured in system settings",
		requiredMode = Schema.RequiredMode.REQUIRED)
	String content,
	@Schema(description = "Whether the authenticated resident has accepted the active version",
		requiredMode = Schema.RequiredMode.REQUIRED)
	boolean consented,
	@Schema(description = "UTC timestamp when the resident accepted the active version, or null if not yet accepted",
		nullable = true)
	Instant consentedAt
) {
}
