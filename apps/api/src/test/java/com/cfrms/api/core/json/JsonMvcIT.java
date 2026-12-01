package com.cfrms.api.core.json;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.ErrorProbeControllers;

@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	TestProbeSecurityConfiguration.class,
	JsonProbeControllers.class,
	ErrorProbeControllers.class
})
@SpringBootTest
@AutoConfigureMockMvc
class JsonMvcIT {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void validJsonRequestSucceedsWithConfiguredConventions() throws Exception {
		String body = """
			{
			  "label":"sample",
			  "observedAt":"2026-11-25T14:30:00Z",
			  "businessDate":"2026-11-25",
			  "phase":"ACTIVE"
			}
			""";

		mockMvc.perform(post("/api/v1/__test/json/echo")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.label").value("sample"))
			.andExpect(jsonPath("$.observedAt").value("2026-11-25T14:30:00Z"))
			.andExpect(jsonPath("$.businessDate").value("2026-11-25"))
			.andExpect(jsonPath("$.phase").value("ACTIVE"));
	}

	@Test
	void unknownJsonFieldReturnsApiErrorBadRequest() throws Exception {
		String body = """
			{
			  "label":"sample",
			  "observedAt":"2026-11-25T14:30:00Z",
			  "businessDate":"2026-11-25",
			  "phase":"ACTIVE",
			  "unexpectedField":true
			}
			""";

		mockMvc.perform(post("/api/v1/__test/json/echo")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.MALFORMED_REQUEST))
			.andExpect(jsonPath("$.fields").value(nullValue()))
			.andExpect(jsonPath("$.trace").doesNotExist())
			.andExpect(jsonPath("$.title").doesNotExist());
	}

	@Test
	void malformedJsonStillReturnsApiError() throws Exception {
		mockMvc.perform(post("/api/v1/__test/json/echo")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{bad"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}
}
