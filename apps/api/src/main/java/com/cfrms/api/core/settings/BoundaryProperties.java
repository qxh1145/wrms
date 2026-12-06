package com.cfrms.api.core.settings;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * GeoJSON feature properties attached to each area boundary polygon in
 * {@code config/boundary.geojson} (AD-17).
 */
@Schema(name = "BoundaryProperties", description = "Ward area metadata attached to each GeoJSON boundary feature")
public record BoundaryProperties(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String areaCode,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name) {
}
