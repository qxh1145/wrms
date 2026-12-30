package com.cfrms.api.integrations.zalo;

import java.util.Arrays;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;

import com.cfrms.api.core.http.OutboundRestClientFactory;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ZaloProperties.class)
public class ZaloClientConfiguration {

	@Bean
	ZaloGraphClient zaloGraphClient(OutboundRestClientFactory outboundRestClientFactory, ZaloProperties properties) {
		return new ZaloGraphRestClient(outboundRestClientFactory, properties);
	}

	@Bean
	@Order(300)
	ApplicationRunner zaloStartupValidator(ZaloProperties properties, Environment environment) {
		return args -> validateAppSecretForActiveProfiles(properties, environment);
	}

	static void validateAppSecretForActiveProfiles(ZaloProperties properties, Environment environment) {
		boolean isLocalProfileActive = Arrays.stream(environment.getActiveProfiles())
			.anyMatch("local"::equalsIgnoreCase);
		if (!isLocalProfileActive && properties.appSecret().isBlank()) {
			throw new IllegalStateException(
				"Missing required Zalo secret 'cfrms.zalo.app-secret' (CFRMS_ZALO_APP_SECRET) outside local profile."
			);
		}
	}
}
