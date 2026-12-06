package com.cfrms.api.core.settings;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Role-scoped configuration payload returned by {@code GET /api/v1/config}.
 * Never includes server secrets (AD-16, AD-21, AD-23 rule 2). Absent role-scoped
 * fields are always serialized as {@code null} (AD-1 rule 3).
 */
@Schema(name = "ConfigProjectionResponse", description = "Role-scoped client configuration projection")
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
		@ArraySchema(arraySchema = @Schema(nullable = true), schema = @Schema(type = "string", format = "date"))
		List<LocalDate> holidays,
		@ArraySchema(arraySchema = @Schema(nullable = true), schema = @Schema(type = "string", format = "date"))
		List<LocalDate> compensatoryWorkdays,
		@Schema(nullable = true) Integer retentionYears,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) BoundaryFeatureCollection boundary) {
}
