package com.cfrms.api.core.http;

import java.net.http.HttpClient;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import com.cfrms.api.core.json.LenientExternalJsonMapper;

import tools.jackson.databind.json.JsonMapper;

/**
 * Builds timeout-aware outbound {@link RestClient} instances for future integrations.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(OutboundHttpProperties.class)
public class OutboundHttpConfiguration {

	@Bean
	HttpClient outboundHttpClient(OutboundHttpProperties properties) {
		return HttpClient.newBuilder()
			.connectTimeout(properties.connectTimeout())
			.build();
	}

	@Bean
	JdkClientHttpRequestFactory outboundClientHttpRequestFactory(HttpClient outboundHttpClient,
			OutboundHttpProperties properties) {
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(outboundHttpClient);
		factory.setReadTimeout(properties.readTimeout());
		return factory;
	}

	@Bean
	OutboundRestClientFactory outboundRestClientFactory(JdkClientHttpRequestFactory outboundClientHttpRequestFactory,
			JsonMapper jsonMapper, LenientExternalJsonMapper lenientExternalJsonMapper) {
		return new OutboundRestClientFactory(outboundClientHttpRequestFactory, jsonMapper,
			lenientExternalJsonMapper.mapper());
	}
}
