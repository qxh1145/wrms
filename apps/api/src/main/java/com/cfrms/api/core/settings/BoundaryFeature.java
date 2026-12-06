package com.cfrms.api.core.settings;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Single GeoJSON Feature entry inside {@link BoundaryFeatureCollection}.
 */
@Schema(name = "BoundaryFeature", description = "Single GeoJSON area boundary feature")
public record BoundaryFeature(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String type,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) BoundaryProperties properties,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) BoundaryGeometry geometry) {
}
