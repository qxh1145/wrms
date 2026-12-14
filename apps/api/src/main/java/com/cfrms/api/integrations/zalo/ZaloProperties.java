package com.cfrms.api.integrations.zalo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Zalo Graph API calls (Story 1.8 / FR-1, AD-6, S0, S4).
 * Redacts {@code appSecret} from {@link #toString()}.
 */
@ConfigurationProperties(prefix = "cfrms.zalo")
public record ZaloProperties(
	String graphBaseUrl,
	String appSecret
) {

	public static final String DEFAULT_GRAPH_BASE_URL = "https://graph.zalo.me";

	public ZaloProperties {
		if (graphBaseUrl == null || graphBaseUrl.isBlank()) {
			graphBaseUrl = DEFAULT_GRAPH_BASE_URL;
		}
		else {
			graphBaseUrl = graphBaseUrl.trim().replaceAll("/+$", "");
		}
		appSecret = appSecret == null ? "" : appSecret;
	}

	@Override
	public String toString() {
		return "ZaloProperties[graphBaseUrl=" + graphBaseUrl + ", appSecret=[REDACTED]]";
	}
}
