package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.cfrms.api.TestcontainersConfiguration;

import jakarta.servlet.http.Cookie;

/**
 * Verifies both sides of the unmapped-route invariant:
 * 1) Route enumeration catches an unprefixed controller route.
 * 2) Global security guard denies requests to that route even for ADMIN.
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	AuthProbeSupport.class,
	UnmappedRouteGuardIT.RogueUnprefixedController.class
})
@SpringBootTest
@AutoConfigureMockMvc
class UnmappedRouteGuardIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	@Qualifier("requestMappingHandlerMapping")
	private RequestMappingHandlerMapping handlerMapping;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void routeEnumerationFlagsUnprefixedRouteAndGuardDeniesIt() throws Exception {
		List<String> violations = handlerMapping.getHandlerMethods().keySet().stream()
			.flatMap(info -> info.getPatternValues().stream())
			.filter(pattern -> !"/error".equals(pattern))
			.filter(pattern -> !SecurityConfiguration.belongsToSingleAllowedPrefix(pattern))
			.toList();

		assertThat(violations).contains("/api/v1/rogue-unmapped");

		UUID adminId = authProbeSupport.insertUser(Role.ADMIN);
		CreatedSession adminSession = authProbeSupport.createSession(adminId, Role.ADMIN);

		mockMvc.perform(get("/api/v1/rogue-unmapped")
				.cookie(new Cookie(authProperties.cookieName(), adminSession.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@RestController
	static class RogueUnprefixedController {

		@GetMapping("/api/v1/rogue-unmapped")
		String rogue() {
			return "should-never-be-reachable";
		}
	}
}
