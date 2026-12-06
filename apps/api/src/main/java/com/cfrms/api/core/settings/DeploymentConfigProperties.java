package com.cfrms.api.core.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment-level metadata and secrets read from environment / deployment config outside
 * the database and seed files (AD-16 rule 4, AD-23 rule 2).
 */
@ConfigurationProperties(prefix = "cfrms.deployment")
public record DeploymentConfigProperties(
		String sourceUrl,
		String commit,
		String signingSecret) {

	public DeploymentConfigProperties {
		sourceUrl = sourceUrl == null ? "" : sourceUrl.trim();
		commit = commit == null ? "" : commit.trim();
		signingSecret = signingSecret == null ? "" : signingSecret.trim();
	}
}
