package com.cfrms.api.core.auth;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AuthProperties.class)
public class AuthConfiguration {

	@Bean
	@ConditionalOnMissingBean(Clock.class)
	Clock authFallbackUtcClock() {
		return Clock.systemUTC();
	}
}
