package com.cfrms.api.core.settings;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * GeoJSON Polygon geometry payload exposed via {@code GET /api/v1/config}.
 */
@Schema(name = "BoundaryGeometry", description = "GeoJSON Polygon geometry coordinates")
public record BoundaryGeometry(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String type,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<List<List<Double>>> coordinates) {
}
