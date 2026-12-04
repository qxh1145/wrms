package com.cfrms.api.core.calendar;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Single authoritative UTC {@link Clock} bean for the backend (AD-27 rule 9).
 */
@Configuration(proxyBeanMethods = false)
public class ClockConfiguration {

	@Bean
	Clock utcClock() {
		return Clock.systemUTC();
	}
}
