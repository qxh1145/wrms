package com.cfrms.api.core.auth;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com.cfrms.api.core.db.ReadOnlyTransactionFilter;
import com.cfrms.api.core.error.ApiAccessDeniedHandler;
import com.cfrms.api.core.error.ApiAuthenticationEntryPoint;

/**
 * Narrow test-only security chain for Story 0.4 probe paths ({@code /api/v1/__test/**}
 * and {@code /api/v1/health-report}) so production {@link SecurityConfiguration} can enforce
 * default-deny on unmapped paths without breaking Story 0.4 probe tests.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestProbeSecurityConfiguration {

	@Bean
	@Order(0)
	SecurityFilterChain testProbeSecurityFilterChain(
			HttpSecurity http,
			ApiAuthenticationEntryPoint authenticationEntryPoint,
			ApiAccessDeniedHandler accessDeniedHandler,
			ReadOnlyTransactionFilter readOnlyTransactionFilter) throws Exception {
		http
			.securityMatcher("/api/v1/__test/**", "/api/v1/health-report")
			.csrf(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler))
			.addFilterAfter(readOnlyTransactionFilter, AuthorizationFilter.class);
		return http.build();
	}
}
