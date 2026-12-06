package com.cfrms.api.core.settings;

import java.util.Arrays;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.GitProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * Exposes validated non-secret deployment metadata ({@code sourceUrl}, {@code commit}) for
 * startup enforcement and {@code GET /api/v1/config} (AD-23 rule 2), and verifies deployment
 * signing secrets are configured outside {@code local}.
 */
@Service
public class DeploymentMetadataService {

	private static final String FALLBACK_LOCAL_COMMIT = "local-dev";

	private final DeploymentConfigProperties properties;
	private final ObjectProvider<GitProperties> gitPropertiesProvider;
	private final Environment environment;

	public DeploymentMetadataService(
			DeploymentConfigProperties properties,
			ObjectProvider<GitProperties> gitPropertiesProvider,
			Environment environment) {
		this.properties = properties;
		this.gitPropertiesProvider = gitPropertiesProvider;
		this.environment = environment;
	}

	public void validateRequiredOutsideLocal() {
		if (!isLocalProfileActive()) {
			if (sourceUrl().isBlank()) {
				throw new IllegalStateException(
					"Missing required deployment config 'cfrms.deployment.source-url' (CFRMS_SOURCE_URL) outside local profile."
				);
			}
			if (properties.signingSecret().isBlank()) {
				throw new IllegalStateException(
					"Missing required deployment secret 'cfrms.deployment.signing-secret' (CFRMS_SIGNING_SECRET) outside local profile."
				);
			}
		}
	}

	public String sourceUrl() {
		return properties.sourceUrl();
	}

	public String commit() {
		if (!properties.commit().isBlank()) {
			return properties.commit();
		}
		GitProperties git = gitPropertiesProvider.getIfAvailable();
		if (git != null) {
			String shortId = git.getShortCommitId();
			if (shortId != null && !shortId.isBlank()) {
				return shortId;
			}
			if (git.getCommitId() != null && !git.getCommitId().isBlank()) {
				return git.getCommitId();
			}
		}
		return isLocalProfileActive() ? FALLBACK_LOCAL_COMMIT : "unknown";
	}

	boolean isLocalProfileActive() {
		return Arrays.stream(environment.getActiveProfiles())
			.anyMatch("local"::equalsIgnoreCase);
	}
}
