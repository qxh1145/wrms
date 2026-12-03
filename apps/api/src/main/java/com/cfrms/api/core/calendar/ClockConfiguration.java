package com.cfrms.api.core.calendar;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the default UTC {@link Clock} bean unless another module supplies one (AD-27 rule 9).
 */
@Configuration(proxyBeanMethods = false)
public class ClockConfiguration {

	@Bean
	@ConditionalOnMissingBean(Clock.class)
	Clock utcClock() {
		return Clock.systemUTC();
	}
}
