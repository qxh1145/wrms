package com.cfrms.api.integrations.ai;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.cfrms.api.core.http.OutboundRestClientFactory;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AiProperties.class)
@EnableScheduling
public class AiClientConfiguration {

	@Bean
	AiRestClient aiRestClient(OutboundRestClientFactory outboundRestClientFactory, AiProperties properties) {
		return new AiRestClient(outboundRestClientFactory, properties);
	}

	@Bean
	InternalAiHealthProbe aiHealthProbe(AiRestClient aiRestClient) {
		return new InternalAiHealthProbe(aiRestClient);
	}
}
