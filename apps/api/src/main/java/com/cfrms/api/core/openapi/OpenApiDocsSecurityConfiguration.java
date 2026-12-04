package com.cfrms.api.core.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Permits springdoc document routes only when documentation is enabled (AD-26 rule 4).
 * <p>
 * Active for {@code local} (Swagger UI / manual inspection) and {@code test}
 * ({@code OpenApiContractIT}). Survives Story 0.7 replacing
 * {@code TemporarySecurityConfiguration}: keep this chain after rebase so
 * {@code /v3/api-docs/**} is not hit by {@code anyRequest().denyAll()} / prefix audit.
 * Documentation paths are not business API prefixes; they stay on this dedicated matcher.
 */
@Configuration(proxyBeanMethods = false)
@Profile({ "local", "test" })
public class OpenApiDocsSecurityConfiguration {

	public static final int ORDER = 1;

	@Bean
	@Order(ORDER)
	SecurityFilterChain openApiDocsSecurityFilterChain(HttpSecurity http) throws Exception {
		http
			.securityMatcher("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**")
			.csrf(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
		return http.build();
	}
}
