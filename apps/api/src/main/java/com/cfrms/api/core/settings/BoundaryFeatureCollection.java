package com.cfrms.api.core.settings;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * GeoJSON FeatureCollection projection of the three non-overlapping ward areas
 * ({@code HOA_CHAU}, {@code HOA_PHUOC}, {@code HOA_XUAN}) returned in {@code GET /api/v1/config}.
 */
@Schema(name = "BoundaryFeatureCollection", description = "GeoJSON FeatureCollection of the three ward areas")
public record BoundaryFeatureCollection(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String type,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<BoundaryFeature> features) {
}
