package com.cfrms.api.core.auth;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Keeps {@link SessionAuthenticationFilter} as a Spring bean for Security-chain injection
 * while disabling Boot's automatic servlet-container registration (AD-27 rule 5).
 */
@Configuration(proxyBeanMethods = false)
public class SessionAuthenticationFilterConfiguration {

	@Bean
	FilterRegistrationBean<SessionAuthenticationFilter> sessionAuthenticationFilterRegistration(
			SessionAuthenticationFilter filter) {
		FilterRegistrationBean<SessionAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
		registration.setEnabled(false);
		return registration;
	}
}
