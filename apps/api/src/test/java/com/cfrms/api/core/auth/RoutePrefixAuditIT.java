package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.cfrms.api.TestcontainersConfiguration;

/**
 * Enumerates every registered application controller route (without the {@code test}
 * profile probes) and asserts each belongs to exactly one allowed {@code /api/v1} prefix
 * (AD-2 rule 3, Story 0.7).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class RoutePrefixAuditIT {

	@Autowired
	@Qualifier("requestMappingHandlerMapping")
	private RequestMappingHandlerMapping handlerMapping;

	@Test
	void everyProductionRouteBelongsToExactlyOneAllowedPrefix() {
		List<String> registeredPatterns = handlerMapping.getHandlerMethods().keySet().stream()
			.flatMap(info -> info.getPatternValues().stream())
			.filter(pattern -> !"/error".equals(pattern))
			// springdoc document routes are outside the /api/v1 business prefixes (AD-26 / Story 0.6).
			.filter(pattern -> !pattern.startsWith("/v3/api-docs"))
			.filter(pattern -> !pattern.startsWith("/swagger-ui"))
			.distinct()
			.toList();

		assertThat(registeredPatterns).isNotEmpty();

		List<String> violations = registeredPatterns.stream()
			.filter(pattern -> !SecurityConfiguration.belongsToSingleAllowedPrefix(pattern))
			.toList();

		assertThat(violations)
			.as("Every route except /error must belong to one of " + SecurityConfiguration.ALLOWED_PREFIXES)
			.isEmpty();
	}
}
