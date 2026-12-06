package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.GuardProbeControllers;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles({ "local", "test" })
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class DevSessionLocalIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JsonMapper jsonMapper;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void devSessionIssuesHttpOnlySecureStrictCookieForWebRoles() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"ADMIN\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("ADMIN"))
			.andExpect(jsonPath("$.clientType").value("WEB"))
			.andExpect(jsonPath("$.token").value(nullValue()))
			.andExpect(header().exists(HttpHeaders.SET_COOKIE))
			.andReturn();

		String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		assertThat(setCookie)
			.contains(authProperties.cookieName() + "=")
			.contains("HttpOnly")
			.contains("Secure")
			.contains("SameSite=Strict");

		Cookie cookie = result.getResponse().getCookie(authProperties.cookieName());
		assertThat(cookie).isNotNull();

		mockMvc.perform(get("/api/v1/admin/__test-guard")
				.cookie(cookie)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("ADMIN"));

		// Calling again reuses the existing synthetic user for that role.
		JsonNode firstBody = jsonMapper.readTree(result.getResponse().getContentAsString());
		MvcResult secondResult = mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"ADMIN\"}"))
			.andExpect(status().isOk())
			.andReturn();
		JsonNode secondBody = jsonMapper.readTree(secondResult.getResponse().getContentAsString());
		assertThat(secondBody.path("userId").asString()).isEqualTo(firstBody.path("userId").asString());
	}

	@Test
	void devSessionIssuesBearerTokenForResidentAndTaskAssignee() throws Exception {
		MvcResult residentResult = mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"RESIDENT\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("RESIDENT"))
			.andExpect(jsonPath("$.clientType").value("MINI_APP"))
			.andExpect(jsonPath("$.token").isString())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andReturn();

		String residentToken = jsonMapper.readTree(residentResult.getResponse().getContentAsString())
			.path("token").asString();

		mockMvc.perform(get("/api/v1/resident/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentToken)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mini_app"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("RESIDENT"));

		MvcResult assigneeResult = mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"TASK_ASSIGNEE\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"))
			.andExpect(jsonPath("$.clientType").value("MOBILE"))
			.andExpect(jsonPath("$.token").isString())
			.andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE))
			.andReturn();

		String assigneeToken = jsonMapper.readTree(assigneeResult.getResponse().getContentAsString())
			.path("token").asString();

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + assigneeToken)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", "0.1.0"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"));
	}

	@Test
	void devSessionRejectsMismatchedClientTypeWithWrongPlatform() throws Exception {
		mockMvc.perform(post("/api/v1/auth/dev-session")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"TASK_ASSIGNEE\",\"clientType\":\"WEB\"}"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.MOBILE.wrongPlatformMessage()));
	}
}
