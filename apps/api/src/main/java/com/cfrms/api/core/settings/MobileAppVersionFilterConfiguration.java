package com.cfrms.api.core.settings;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Keeps {@link MobileAppVersionFilter} managed solely by Spring Security's filter chain
 * (AD-27 rule 5).
 */
@Configuration(proxyBeanMethods = false)
public class MobileAppVersionFilterConfiguration {

	@Bean
	FilterRegistrationBean<MobileAppVersionFilter> mobileAppVersionFilterRegistration(
			MobileAppVersionFilter filter) {
		FilterRegistrationBean<MobileAppVersionFilter> registration = new FilterRegistrationBean<>(filter);
		registration.setEnabled(false);
		return registration;
	}
}
