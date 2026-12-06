package com.cfrms.api.integrations.ai;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.cfrms.api.core.http.OutboundRestClientFactory;

public class AiRestClient {

	private final RestClient restClient;

	AiRestClient(OutboundRestClientFactory factory, AiProperties properties) {
		this.restClient = factory.strictBuilder().baseUrl(properties.baseUrl()).build();
	}

	public AiModuleHealthResponse health() {
		return restClient.get().uri("/health").retrieve().body(AiModuleHealthResponse.class);
	}

	public AiAnalyzeResponse analyze(AiAnalyzeRequest request) {
		return restClient.post().uri("/v1/analyze").body(request).retrieve().body(AiAnalyzeResponse.class);
	}

	public boolean isReachable() {
		try {
			AiModuleHealthResponse health = health();
			return health != null && "UP".equalsIgnoreCase(health.status());
		}
		catch (RestClientException ex) {
			return false;
		}
	}
}
