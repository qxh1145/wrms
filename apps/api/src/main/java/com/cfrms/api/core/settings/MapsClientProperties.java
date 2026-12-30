package com.cfrms.api.core.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Browser Maps JavaScript API keys from deployment config (AD-21). The Mini App
 * key is projected only to {@code RESIDENT} via {@code GET /api/v1/config}.
 * Geocoding keys stay on the backend and are never returned here.
 */
@ConfigurationProperties(prefix = "cfrms.maps")
public record MapsClientProperties(String miniAppBrowserKey) {

	public MapsClientProperties {
		miniAppBrowserKey = miniAppBrowserKey == null ? "" : miniAppBrowserKey.trim();
	}

	/** Browser key for the Mini App, or {@code null} when unset so JSON omits the field. */
	public String miniAppBrowserKeyOrNull() {
		return miniAppBrowserKey.isBlank() ? null : miniAppBrowserKey;
	}
}
