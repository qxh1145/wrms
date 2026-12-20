package com.cfrms.api.core.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.filter.CorsFilter;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.Filter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class JsonRequestLoggingIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private RequestIdLoggingFilter requestIdLoggingFilter;

	@Autowired
	private List<FilterRegistrationBean<?>> filterRegistrationBeans;

	@Autowired
	@Qualifier("securityFilterChain")
	private SecurityFilterChain securityFilterChain;

	@BeforeEach
	void clean() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void servletRegistrationDisabledAndRunsBeforeCorsFilterInSecurityChain() {
		FilterRegistrationBean<?> registration = filterRegistrationBeans.stream()
			.filter(bean -> bean.getFilter() == requestIdLoggingFilter)
			.findFirst()
			.orElseThrow();
		assertThat(registration.isEnabled()).isFalse();

		List<Filter> filters = securityFilterChain.getFilters();
		int loggingIdx = indexOf(filters, RequestIdLoggingFilter.class);
		int corsIdx = indexOf(filters, CorsFilter.class);
		int sessionIdx = indexOf(filters, SessionAuthenticationFilter.class);

		assertThat(loggingIdx).isGreaterThanOrEqualTo(0);
		assertThat(corsIdx).isGreaterThan(loggingIdx);
		assertThat(sessionIdx).isGreaterThan(corsIdx);
	}

	@Test
	void emitsExactlyOneJsonStdoutLogPerRequestWithoutTokensFilesQueryOrPostBodyData(CapturedOutput output)
			throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-log-test");
		CreatedSession session = authProbeSupport.createSession(residentId, Role.RESIDENT);
		UUID fileId = UUID.randomUUID();
		String configReqId = "req-demo-verify-1234";
		String filesReqId = "req-files-verify-5678";
		String postReqId = "req-post-body-9012";

		MvcResult configResult = mockMvc.perform(get("/api/v1/config")
				.header(RequestIdLoggingFilter.REQUEST_ID_HEADER, configReqId)
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mini_app")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken()))
			.andExpect(status().isOk())
			.andExpect(header().string(RequestIdLoggingFilter.REQUEST_ID_HEADER, configReqId))
			.andReturn();

		assertThat(configResult.getResponse().getHeader(RequestIdLoggingFilter.REQUEST_ID_HEADER))
			.isEqualTo(configReqId);

		mockMvc.perform(get("/api/v1/files/{id}", fileId)
				.queryParam("expires", "1999999999")
				.queryParam("reveal", "0")
				.queryParam("sig", "deadbeefsecret999")
				.header(RequestIdLoggingFilter.REQUEST_ID_HEADER, filesReqId))
			.andExpect(status().isForbidden());

		String sensitiveBody = """
			{
			  "username": "user-body-probe",
			  "password": "SecretPassword99!",
			  "description": "Mo ta rac thai bi mat",
			  "phone": "0901234567",
			  "lat": 16.012345,
			  "lng": 108.234567
			}
			""";
		mockMvc.perform(post("/api/v1/auth/login")
				.header(RequestIdLoggingFilter.REQUEST_ID_HEADER, postReqId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(sensitiveBody))
			.andExpect(status().isBadRequest());

		List<JsonNode> requestLogEntries = Arrays.stream(output.getOut().split("\\R"))
			.map(String::trim)
			.filter(line -> line.startsWith("{") && line.contains("http_request"))
			.map(line -> jsonMapper.readTree(line))
			.toList();

		List<JsonNode> configEntries = requestLogEntries.stream()
			.filter(node -> configReqId.equals(node.path("requestId").asText()))
			.toList();
		assertThat(configEntries)
			.hasSize(1)
			.allSatisfy(node -> assertThat(node.path("message").asText()).contains("/api/v1/config"));

		List<JsonNode> filesEntries = requestLogEntries.stream()
			.filter(node -> filesReqId.equals(node.path("requestId").asText()))
			.toList();
		assertThat(filesEntries)
			.hasSize(1)
			.allSatisfy(node -> assertThat(node.path("message").asText()).contains("/api/v1/files/" + fileId));

		List<JsonNode> postEntries = requestLogEntries.stream()
			.filter(node -> postReqId.equals(node.path("requestId").asText()))
			.toList();
		assertThat(postEntries)
			.hasSize(1)
			.allSatisfy(node -> assertThat(node.path("message").asText()).contains("method=POST path=/api/v1/auth/login"));

		String allOut = output.getOut();
		assertThat(allOut).doesNotContain(session.rawToken());
		assertThat(allOut).doesNotContain("deadbeefsecret999");
		assertThat(allOut).doesNotContain("expires=1999999999");
		assertThat(allOut).doesNotContain("SecretPassword99!");
		assertThat(allOut).doesNotContain("Mo ta rac thai bi mat");
		assertThat(allOut).doesNotContain("0901234567");
		assertThat(allOut).doesNotContain("16.012345");
		assertThat(allOut).doesNotContain("108.234567");
	}

	private static int indexOf(List<Filter> filters, Class<? extends Filter> target) {
		for (int i = 0; i < filters.size(); i++) {
			if (target.isInstance(filters.get(i))) {
				return i;
			}
		}
		return -1;
	}
}
