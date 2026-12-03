package com.cfrms.api.integrations.ai;

import com.cfrms.api.core.health.AiHealthProbe;

public class InternalAiHealthProbe implements AiHealthProbe {

	private final AiRestClient aiRestClient;

	InternalAiHealthProbe(AiRestClient aiRestClient) {
		this.aiRestClient = aiRestClient;
	}

	@Override
	public boolean isAvailable() {
		return aiRestClient.isReachable();
	}
}
