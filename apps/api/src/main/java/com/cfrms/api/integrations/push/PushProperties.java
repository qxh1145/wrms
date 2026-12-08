package com.cfrms.api.integrations.push;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment configuration for Firebase Cloud Messaging HTTP v1 push delivery
 * (AD-10 rule 5 &amp; rule 6, M6).
 */
@ConfigurationProperties(prefix = "cfrms.push.fcm")
public record PushProperties(
	boolean enabled,
	String credentialsPath,
	String credentialsJson,
	String projectId
) {
}
