package com.cfrms.api.core.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Keeps {@link RequestIdLoggingFilter} managed inside Spring Security's filter chain
 * while disabling duplicate automatic servlet-container registration.
 */
@Configuration(proxyBeanMethods = false)
public class RequestIdLoggingFilterConfiguration {

	@Bean
	FilterRegistrationBean<RequestIdLoggingFilter> requestIdLoggingFilterRegistration(
			RequestIdLoggingFilter filter) {
		FilterRegistrationBean<RequestIdLoggingFilter> registration = new FilterRegistrationBean<>(filter);
		registration.setEnabled(false);
		return registration;
	}
}
