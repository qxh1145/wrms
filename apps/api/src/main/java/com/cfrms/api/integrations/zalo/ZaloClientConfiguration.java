package com.cfrms.api.integrations.zalo;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cfrms.api.core.http.OutboundRestClientFactory;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ZaloProperties.class)
public class ZaloClientConfiguration {

	@Bean
	ZaloGraphClient zaloGraphClient(OutboundRestClientFactory outboundRestClientFactory, ZaloProperties properties) {
		return new ZaloGraphRestClient(outboundRestClientFactory, properties);
	}
}
