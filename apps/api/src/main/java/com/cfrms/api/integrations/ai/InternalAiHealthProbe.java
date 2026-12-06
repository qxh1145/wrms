package com.cfrms.api.integrations.ai;

import org.springframework.scheduling.annotation.Scheduled;

import com.cfrms.api.core.health.AiHealthProbe;

public class InternalAiHealthProbe implements AiHealthProbe {

	private final AiRestClient aiRestClient;
	private volatile boolean available;

	InternalAiHealthProbe(AiRestClient aiRestClient) {
		this.aiRestClient = aiRestClient;
	}

	@Override
	public boolean isAvailable() {
		return available;
	}

	@Scheduled(fixedDelay = 10_000, initialDelay = 0)
	void refreshAvailability() {
		available = aiRestClient.isReachable();
	}
}
