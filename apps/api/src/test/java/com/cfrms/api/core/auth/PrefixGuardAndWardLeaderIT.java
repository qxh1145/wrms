package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;

import jakarta.servlet.http.Cookie;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class PrefixGuardAndWardLeaderIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void wardLeaderGets403OnNonGetUnderOfficerAndOnAnyAdminRoute() throws Exception {
		CreatedSession leader = issueSession(Role.WARD_LEADER);

		// Allowed reads under /officer (including /officer/queue)
		mockMvc.perform(withSession(get("/api/v1/officer/queue"), leader))
			.andExpect(status().isOk());
		mockMvc.perform(withSession(head("/api/v1/officer/queue"), leader))
			.andExpect(status().isOk());
		mockMvc.perform(withSession(get("/api/v1/officer/__test-guard"), leader))
			.andExpect(status().isOk());
		mockMvc.perform(withSession(head("/api/v1/officer/__test-guard"), leader))
			.andExpect(status().isOk());

		// Non-GET/HEAD under /officer -> 403
		mockMvc.perform(withSession(post("/api/v1/officer/__test-guard"), leader))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		mockMvc.perform(withSession(put("/api/v1/officer/__test-guard"), leader))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		mockMvc.perform(withSession(delete("/api/v1/officer/__test-guard"), leader))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		// Any route under /admin -> 403
		mockMvc.perform(withSession(get("/api/v1/admin/__test-guard"), leader))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		mockMvc.perform(withSession(post("/api/v1/admin/__test-guard"), leader))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void prefixGuardEnforcesRoleIsolationAndDefaultDeny() throws Exception {
		CreatedSession resident = issueSession(Role.RESIDENT);
		CreatedSession assignee = issueSession(Role.TASK_ASSIGNEE);
		CreatedSession officer = issueSession(Role.WARD_OFFICER);
		CreatedSession admin = issueSession(Role.ADMIN);

		// Cross-prefix checks
		mockMvc.perform(withSession(get("/api/v1/resident/__test-guard"), admin))
			.andExpect(status().isForbidden());
		mockMvc.perform(withSession(get("/api/v1/assignee/__test-guard"), officer))
			.andExpect(status().isForbidden());
		mockMvc.perform(withSession(get("/api/v1/admin/__test-guard"), officer))
			.andExpect(status().isForbidden());
		mockMvc.perform(withSession(get("/api/v1/officer/queue"), officer))
			.andExpect(status().isForbidden());
		mockMvc.perform(withSession(get("/api/v1/officer/__test-guard"), resident))
			.andExpect(status().isForbidden());
		mockMvc.perform(withSession(get("/api/v1/admin/__test-guard"), assignee))
			.andExpect(status().isForbidden());

		// Shared prefixes
		mockMvc.perform(withSession(get("/api/v1/me/__test-guard"), resident)).andExpect(status().isOk());
		mockMvc.perform(withSession(get("/api/v1/config/__test-guard"), officer)).andExpect(status().isOk());
		mockMvc.perform(withSession(post("/api/v1/uploads/__test-guard"), admin)).andExpect(status().isOk());

		// Unmapped routes are denied by default even for ADMIN
		mockMvc.perform(withSession(get("/api/v1/unmapped-anything"), admin))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		mockMvc.perform(get("/api/v1/unmapped-anything"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	private CreatedSession issueSession(Role role) {
		UUID userId = authProbeSupport.insertUser(role);
		return authProbeSupport.createSession(userId, role);
	}

	private MockHttpServletRequestBuilder withSession(MockHttpServletRequestBuilder builder, CreatedSession session) {
		if (session.clientType() == ClientType.WEB) {
			return builder
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue());
		}
		builder
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
			.header(SessionAuthenticationFilter.CLIENT_HEADER, session.clientType().wireValue());
		if (session.clientType() == ClientType.MOBILE) {
			builder.header("X-App-Version", "0.1.0");
		}
		return builder;
	}
}
