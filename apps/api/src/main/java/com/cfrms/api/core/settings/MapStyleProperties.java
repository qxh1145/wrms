package com.cfrms.api.core.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Public MapLibre style URL from deployment config (AD-21). Projected to every
 * authenticated role via {@code GET /api/v1/config}. Not a secret.
 */
@ConfigurationProperties(prefix = "cfrms.maps")
public record MapStyleProperties(String mapStyleUrl) {

	public MapStyleProperties {
		mapStyleUrl = mapStyleUrl == null ? "" : mapStyleUrl.trim();
	}

	/** Style URL for clients, or {@code null} when unset so JSON omits the field. */
	public String mapStyleUrlOrNull() {
		return mapStyleUrl.isBlank() ? null : mapStyleUrl;
	}
}
