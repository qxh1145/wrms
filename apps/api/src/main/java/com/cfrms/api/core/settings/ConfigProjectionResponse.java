package com.cfrms.api.core.settings;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Role-scoped configuration payload returned by {@code GET /api/v1/config}.
 * Never includes server secrets (AD-16, AD-21, AD-23 rule 2).
 */
@Schema(name = "ConfigProjectionResponse", description = "Role-scoped client configuration projection")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConfigProjectionResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String role,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String sourceUrl,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String commit,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String timezone,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) int maxPhotosPerReport,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) int maxUploadSizeMb,
		@Schema(nullable = true) String minMobileAppVersion,
		@Schema(nullable = true) Integer defaultProcessingWorkingDays,
		@Schema(nullable = true) String nightWindowStart,
		@Schema(nullable = true) String nightWindowEnd,
		@Schema(nullable = true) Integer duplicateRadiusMeters,
		@Schema(nullable = true) List<LocalDate> holidays,
		@Schema(nullable = true) List<LocalDate> compensatoryWorkdays,
		@Schema(nullable = true) Integer retentionYears,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) BoundaryFeatureCollection boundary,
		@Schema(nullable = true, description = "MapLibre style URL served by the project /map/ host; all roles")
		String mapStyleUrl) {
}
