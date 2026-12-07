package com.cfrms.api.modules.catalog;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment-level catalog configuration (AD-16 rule 4, Story 1.1).
 */
@ConfigurationProperties(prefix = "cfrms.catalog")
public record CatalogProperties(String pilotDomainCode) {

	public CatalogProperties {
		pilotDomainCode = pilotDomainCode == null ? "" : pilotDomainCode.trim();
	}
}
