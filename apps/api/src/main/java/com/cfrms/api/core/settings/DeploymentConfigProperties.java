package com.cfrms.api.core.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment-level metadata read from environment / configuration outside the database
 * (AD-16 rule 4, AD-23 rule 2).
 */
@ConfigurationProperties(prefix = "cfrms.deployment")
public record DeploymentConfigProperties(
		String sourceUrl,
		String commit) {

	public DeploymentConfigProperties {
		sourceUrl = sourceUrl == null ? "" : sourceUrl.trim();
		commit = commit == null ? "" : commit.trim();
	}
}
