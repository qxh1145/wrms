package com.cfrms.api.core.auth;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.cfrms.api.core.db.ReadOnlyTransactionFilter;
import com.cfrms.api.core.error.ApiAccessDeniedHandler;
import com.cfrms.api.core.error.ApiAuthenticationEntryPoint;
import com.cfrms.api.core.logging.RequestIdLoggingFilter;
import com.cfrms.api.core.settings.MobileAppVersionFilter;

/**
 * Global security configuration enforcing server-side sessions, role-prefix guard,
 * read-only WARD_LEADER enforcement, and default-deny for unmapped routes (AD-2, AD-3,
 * AD-4, AD-5, AD-27 rule 5).
 * <p>
 * Ordering: {@link SessionAuthenticationFilter} → {@link MobileAppVersionFilter} →
 * {@link AuthorizationFilter} → {@link ReadOnlyTransactionFilter} → DispatcherServlet.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class SecurityConfiguration {

	public static final List<String> ALLOWED_PREFIXES = List.of(
		"/api/v1/resident",
		"/api/v1/assignee",
		"/api/v1/officer",
		"/api/v1/admin",
		"/api/v1/auth",
		"/api/v1/me",
		"/api/v1/config",
		"/api/v1/uploads",
		"/api/v1/files",
		"/api/v1/health"
	);

	@Bean
	@Order(11) // After OpenApiDocsSecurityConfiguration (order 1) on local/test.
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			CorsConfigurationSource corsConfigurationSource,
			RequestIdLoggingFilter requestIdLoggingFilter,
			ApiAuthenticationEntryPoint authenticationEntryPoint,
			ApiAccessDeniedHandler accessDeniedHandler,
			SessionAuthenticationFilter sessionAuthenticationFilter,
			MobileAppVersionFilter mobileAppVersionFilter,
			ReadOnlyTransactionFilter readOnlyTransactionFilter) throws Exception {
		http
			.cors(cors -> cors.configurationSource(corsConfigurationSource))
			.csrf(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.GET, "/api/v1/health").permitAll()
				.requestMatchers(HttpMethod.HEAD, "/api/v1/health").permitAll()
				// /auth/logout is idempotent (permitAll): the session filter still validates CSRF and
				// authenticates when a valid session exists, but an expired session must not block it.
				.requestMatchers("/api/v1/auth/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/v1/files/**").permitAll()
				.requestMatchers(HttpMethod.HEAD, "/api/v1/files/**").permitAll()
				.requestMatchers("/error").permitAll()
				.requestMatchers("/api/v1/resident/**").hasRole(Role.RESIDENT.name())
				.requestMatchers("/api/v1/assignee/**").hasRole(Role.TASK_ASSIGNEE.name())
				.requestMatchers(HttpMethod.GET, "/api/v1/officer/queue").hasRole(Role.WARD_LEADER.name())
				.requestMatchers(HttpMethod.HEAD, "/api/v1/officer/queue").hasRole(Role.WARD_LEADER.name())
				.requestMatchers("/api/v1/officer/queue").denyAll()
				.requestMatchers(HttpMethod.GET, "/api/v1/officer/**").hasAnyRole(
					Role.WARD_OFFICER.name(), Role.WARD_LEADER.name())
				.requestMatchers(HttpMethod.HEAD, "/api/v1/officer/**").hasAnyRole(
					Role.WARD_OFFICER.name(), Role.WARD_LEADER.name())
				.requestMatchers("/api/v1/officer/**").hasRole(Role.WARD_OFFICER.name())
				.requestMatchers("/api/v1/admin/**").hasRole(Role.ADMIN.name())
				.requestMatchers(HttpMethod.GET, "/api/v1/me/**").authenticated()
				.requestMatchers(HttpMethod.HEAD, "/api/v1/me/**").authenticated()
				.requestMatchers("/api/v1/me/**").authenticated()
				.requestMatchers(HttpMethod.GET, "/api/v1/config/**").authenticated()
				.requestMatchers(HttpMethod.HEAD, "/api/v1/config/**").authenticated()
				.requestMatchers("/api/v1/config/**").denyAll()
				.requestMatchers("/api/v1/uploads/**").hasAnyRole(
					Role.RESIDENT.name(), Role.TASK_ASSIGNEE.name(), Role.WARD_OFFICER.name(), Role.ADMIN.name())
				.anyRequest().denyAll())
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler))
			.addFilterBefore(requestIdLoggingFilter, CorsFilter.class)
			.addFilterBefore(sessionAuthenticationFilter, AuthorizationFilter.class)
			.addFilterBefore(mobileAppVersionFilter, AuthorizationFilter.class)
			.addFilterAfter(readOnlyTransactionFilter, AuthorizationFilter.class);
		return http.build();
	}

	/**
	 * Checks whether a registered Spring MVC path pattern belongs to exactly one allowed
	 * {@code /api/v1} prefix (segment-boundary match).
	 */
	public static boolean belongsToSingleAllowedPrefix(String pattern) {
		if (pattern == null || pattern.isBlank()) {
			return false;
		}
		int matches = 0;
		for (String prefix : ALLOWED_PREFIXES) {
			if (pattern.equals(prefix) || pattern.startsWith(prefix + "/")) {
				matches++;
			}
		}
		return matches == 1;
	}
}
