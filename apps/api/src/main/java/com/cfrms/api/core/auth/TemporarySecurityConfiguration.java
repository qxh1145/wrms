package com.cfrms.api.core.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import com.cfrms.api.core.db.ReadOnlyTransactionFilter;
import com.cfrms.api.core.error.ApiAccessDeniedHandler;
import com.cfrms.api.core.error.ApiAuthenticationEntryPoint;

/**
 * Temporary security until Story 0.7. Allows anonymous {@code GET /api/v1/health}, keeps a
 * secure default for other routes, routes auth failures through {@code core.error}, and
 * registers {@link ReadOnlyTransactionFilter} in the security chain only (AD-27 rule 5).
 * <p>
 * Ordering today: authorization → read-only transaction filter → DispatcherServlet.
 * Story 0.7 must insert the session filter before this read-only filter and replace the
 * rest of this configuration.
 */
@Configuration
@EnableWebSecurity
public class TemporarySecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			ApiAuthenticationEntryPoint authenticationEntryPoint,
			ApiAccessDeniedHandler accessDeniedHandler,
			ReadOnlyTransactionFilter readOnlyTransactionFilter) throws Exception {
		http
			.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
			.httpBasic(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.GET, "/api/v1/health").permitAll()
				.requestMatchers(HttpMethod.HEAD, "/api/v1/health").permitAll()
				.requestMatchers("/error").permitAll()
				.anyRequest().authenticated())
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler))
			// After authorization so 401/403 do not open a DB transaction. After the future
			// session filter (Story 0.7). Not registered as a servlet FilterRegistrationBean.
			.addFilterAfter(readOnlyTransactionFilter, AuthorizationFilter.class);
		return http.build();
	}
}
