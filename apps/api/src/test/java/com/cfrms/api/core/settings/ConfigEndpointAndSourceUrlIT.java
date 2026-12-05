package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.http.Cookie;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class ConfigEndpointAndSourceUrlIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JdbcConnectionDetails jdbcConnectionDetails;

	@BeforeEach
	void cleanAuthAndSeedSecret() {
		authProbeSupport.cleanAuthTables();
		jdbcTemplate.update(
			"UPDATE setting SET value = 'super-secret-value-never-exposed' WHERE key = ?",
			SettingKey.WEBHOOK_SIGNING_SECRET.key()
		);
	}

	@Test
	void unauthenticatedRequestToConfigIsRejectedWith401() throws Exception {
		mockMvc.perform(get("/api/v1/config"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	@Test
	void residentProjectionContainsBoundarySourceUrlCommitAndNoOperationalOrSecretFields() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.RESIDENT))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("RESIDENT"))
			.andExpect(jsonPath("$.sourceUrl").value("https://github.com/cfrms/wrms"))
			.andExpect(jsonPath("$.commit").isNotEmpty())
			.andExpect(jsonPath("$.timezone").value("Asia/Ho_Chi_Minh"))
			.andExpect(jsonPath("$.maxPhotosPerReport").value(5))
			.andExpect(jsonPath("$.maxUploadSizeMb").value(10))
			.andExpect(jsonPath("$.boundary.type").value("FeatureCollection"))
			.andExpect(jsonPath("$.boundary.features", hasSize(3)))
			.andExpect(jsonPath("$.minMobileAppVersion").doesNotExist())
			.andExpect(jsonPath("$.nightWindowStart").doesNotExist())
			.andExpect(jsonPath("$.duplicateRadiusMeters").doesNotExist())
			.andExpect(jsonPath("$.retentionYears").doesNotExist())
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());
	}

	@Test
	void taskAssigneeProjectionIncludesMinMobileAppVersionWithoutAdminOrOfficerFields() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.TASK_ASSIGNEE))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"))
			.andExpect(jsonPath("$.minMobileAppVersion").value("1.0.0"))
			.andExpect(jsonPath("$.nightWindowStart").doesNotExist())
			.andExpect(jsonPath("$.retentionYears").doesNotExist())
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());
	}

	@Test
	void wardOfficerProjectionIncludesOperationalSettingsWithoutRetentionYears() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.WARD_OFFICER))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("WARD_OFFICER"))
			.andExpect(jsonPath("$.defaultProcessingWorkingDays").value(10))
			.andExpect(jsonPath("$.nightWindowStart").value("22:00"))
			.andExpect(jsonPath("$.nightWindowEnd").value("06:00"))
			.andExpect(jsonPath("$.duplicateRadiusMeters").value(100))
			.andExpect(jsonPath("$.holidays", hasSize(4)))
			.andExpect(jsonPath("$.minMobileAppVersion").doesNotExist())
			.andExpect(jsonPath("$.retentionYears").doesNotExist())
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());
	}

	@Test
	void adminProjectionIncludesRetentionYearsAndStillNeverExposesSecrets() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.ADMIN))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("ADMIN"))
			.andExpect(jsonPath("$.minMobileAppVersion").value("1.0.0"))
			.andExpect(jsonPath("$.defaultProcessingWorkingDays").value(10))
			.andExpect(jsonPath("$.retentionYears").value(5))
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());

		UUID adminId = authProbeSupport.insertUser(Role.ADMIN);
		CreatedSession adminSession = authProbeSupport.createSession(adminId, Role.ADMIN);
		mockMvc.perform(post("/api/v1/config")
				.cookie(new Cookie(authProperties.cookieName(), adminSession.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden());
	}

	@Test
	void failsStartupOutsideLocalWhenSourceUrlIsMissingButAllowsLocalWithoutSourceUrl() {
		assertThatThrownBy(() -> {
			try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
				.web(WebApplicationType.NONE)
				.profiles("prod")
				.run(
					"--cfrms.deployment.source-url=",
					"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
					"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
					"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
					"--spring.flyway.out-of-order=true"
				)) {
				// expected failure
			}
		})
			.hasStackTraceContaining("source-url");

		try (ConfigurableApplicationContext localCtx = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("local")
			.run(
				"--cfrms.deployment.source-url=",
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			assertThat(localCtx.isActive()).isTrue();
		}
	}

	private MockHttpServletRequestBuilder authenticatedGet(Role role) {
		UUID userId = authProbeSupport.insertUser(role);
		CreatedSession session = authProbeSupport.createSession(userId, role);
		MockHttpServletRequestBuilder builder = get("/api/v1/config")
			.header(SessionAuthenticationFilter.CLIENT_HEADER, role.expectedClientType().wireValue());
		if (role.expectedClientType().usesCookie()) {
			builder.cookie(new Cookie(authProperties.cookieName(), session.rawToken()));
		}
		else {
			builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken());
		}
		return builder;
	}

	private static void assertNoSecretsLeaked(String rawJson) {
		assertThat(rawJson).doesNotContain("super-secret-value-never-exposed");
		assertThat(rawJson).doesNotContain("webhookSigningSecret");
		assertThat(rawJson).doesNotContain("webhook_signing_secret");
	}
}
