package com.cfrms.api.core.settings;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * GeoJSON Polygon or MultiPolygon geometry payload exposed via {@code GET /api/v1/config}.
 */
@Schema(name = "BoundaryGeometry", description = "GeoJSON Polygon or MultiPolygon geometry coordinates")
public record BoundaryGeometry(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = { "Polygon", "MultiPolygon" })
		String type,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, type = "array",
			description = "GeoJSON coordinate rings (3D array for Polygon, 4D array for MultiPolygon)")
		List<?> coordinates) {
}
