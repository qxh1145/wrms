package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.logging.RequestIdLoggingFilter;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("demo")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(properties = {
	"cfrms.deployment.source-url=https://github.com/cfrms/wrms",
	"cfrms.deployment.commit=0123456789abcdef0123456789abcdef01234567",
	"cfrms.deployment.signing-secret=demo-test-signing-secret",
	"cfrms.zalo.app-secret=demo-test-only-zalo-secret",
	"cfrms.accounts.initial-admin.username=demo-test-admin",
	"cfrms.accounts.initial-admin.password=demo-test-only-fixture",
	"cfrms.auth.trusted-proxy-cidrs=172.30.10.10/32",
	"cfrms.storage.root-dir=${java.io.tmpdir}/cfrms-demo-policy-uploads",
	"cfrms.jobs.enabled=false"
})
@AutoConfigureMockMvc
class DemoSecurityPolicyIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ClientIpResolver clientIpResolver;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private Environment environment;

	@Autowired
	private CorsProperties corsProperties;

	@Autowired
	private JsonMapper jsonMapper;

	@AfterEach
	void cleanAuth() {
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void loadsRealDemoProfileConfigAndEmitsJsonStdoutWithRequestId(CapturedOutput output) throws Exception {
		assertThat(corsProperties.allowedOrigins()).containsExactly("https://h5.zdn.vn");
		assertThat(corsProperties.allowCredentials()).isFalse();
		assertThat(environment.getProperty("logging.structured.format.console")).isEqualTo("logstash");
		assertThat(environment.getProperty("server.forward-headers-strategy")).isEqualTo("none");

		String reqId = "req-demo-profile-9001";
		mockMvc.perform(get("/api/v1/health")
				.header(RequestIdLoggingFilter.REQUEST_ID_HEADER, reqId))
			.andExpect(status().isOk());

		List<JsonNode> matching = Arrays.stream(output.getOut().split("\\R"))
			.map(String::trim)
			.filter(line -> line.startsWith("{") && line.contains(reqId))
			.map(line -> jsonMapper.readTree(line))
			.toList();

		assertThat(matching)
			.hasSize(1)
			.allSatisfy(node -> {
				assertThat(node.path("requestId").asText()).isEqualTo(reqId);
				assertThat(node.path("message").asText()).contains("/api/v1/health");
			});
	}

	@Test
	void corsAllowsOnlyMiniAppOriginWithoutCredentialsAndRejectsOtherOrigins() throws Exception {
		mockMvc.perform(options("/api/v1/health")
				.header(HttpHeaders.ORIGIN, "https://h5.zdn.vn")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
					"Authorization, Content-Type, X-Client, X-App-Version, Idempotency-Key"))
			.andExpect(status().isOk())
			.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://h5.zdn.vn"))
			.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));

		mockMvc.perform(options("/api/v1/health")
				.header(HttpHeaders.ORIGIN, "https://evil.example")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
			.andExpect(status().isForbidden())
			.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
	}

	@Test
	void springdocEndpointsAreDisabledInDemoProfile() throws Exception {
		assertThat(environment.getProperty("springdoc.api-docs.enabled", Boolean.class)).isFalse();
		assertThat(environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class)).isFalse();

		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/swagger-ui.html"))
			.andExpect(status().isUnauthorized());

		UUID adminId = authProbeSupport.insertUser(Role.ADMIN);
		CreatedSession adminSession = authProbeSupport.createSession(adminId, Role.ADMIN);
		mockMvc.perform(get("/v3/api-docs")
				.cookie(new Cookie(authProperties.cookieName(), adminSession.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden());
		mockMvc.perform(get("/swagger-ui.html")
				.cookie(new Cookie(authProperties.cookieName(), adminSession.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden());
	}

	@Test
	void ignoresSpoofedForwardedForAndTrustsConfiguredCaddyProxyIp() {
		MockHttpServletRequest spoofedDirect = new MockHttpServletRequest();
		spoofedDirect.setRemoteAddr("198.51.100.25");
		spoofedDirect.addHeader("X-Forwarded-For", "203.0.113.9");
		assertThat(clientIpResolver.resolve(spoofedDirect)).isEqualTo("198.51.100.25");

		MockHttpServletRequest fromCaddy = new MockHttpServletRequest();
		fromCaddy.setRemoteAddr("172.30.10.10");
		fromCaddy.addHeader("X-Forwarded-For", "203.0.113.9");
		assertThat(clientIpResolver.resolve(fromCaddy)).isEqualTo("203.0.113.9");
	}
}
