package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.greaterThan;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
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
	private JdbcConnectionDetails jdbcConnectionDetails;

	@BeforeEach
	void cleanAuth() {
		authProbeSupport.cleanAuthTables();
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
			.andExpect(jsonPath("$.mapStyleUrl").value("https://maps.example.test/map/style.json"))
			.andExpect(jsonPath("$.miniAppMapsApiKey").doesNotExist())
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
			.andExpect(jsonPath("$.minMobileAppVersion").value("0.1.0"))
			.andExpect(jsonPath("$.mapStyleUrl").value("https://maps.example.test/map/style.json"))
			.andExpect(jsonPath("$.miniAppMapsApiKey").doesNotExist())
			.andExpect(jsonPath("$.nightWindowStart").doesNotExist())
			.andExpect(jsonPath("$.retentionYears").doesNotExist())
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());
	}

	@Test
	void wardLeaderProjectionIncludesMapStyleUrlWithoutMiniAppMapsKey() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.WARD_LEADER))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("WARD_LEADER"))
			.andExpect(jsonPath("$.mapStyleUrl").value("https://maps.example.test/map/style.json"))
			.andExpect(jsonPath("$.miniAppMapsApiKey").doesNotExist())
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
			.andExpect(jsonPath("$.holidays", hasSize(greaterThan(20))))
			.andExpect(jsonPath("$.compensatoryWorkdays", hasSize(1)))
			.andExpect(jsonPath("$.minMobileAppVersion").doesNotExist())
			.andExpect(jsonPath("$.mapStyleUrl").value("https://maps.example.test/map/style.json"))
			.andExpect(jsonPath("$.miniAppMapsApiKey").doesNotExist())
			.andExpect(jsonPath("$.retentionYears").doesNotExist())
			.andReturn();

		assertNoSecretsLeaked(result.getResponse().getContentAsString());
	}

	@Test
	void adminProjectionIncludesRetentionYearsAndStillNeverExposesSecrets() throws Exception {
		MvcResult result = mockMvc.perform(authenticatedGet(Role.ADMIN))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("ADMIN"))
			.andExpect(jsonPath("$.minMobileAppVersion").value("0.1.0"))
			.andExpect(jsonPath("$.defaultProcessingWorkingDays").value(10))
			.andExpect(jsonPath("$.mapStyleUrl").value("https://maps.example.test/map/style.json"))
			.andExpect(jsonPath("$.miniAppMapsApiKey").doesNotExist())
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
	void failsStartupOutsideLocalWhenSourceUrlOrSigningSecretIsMissingButAllowsLocalWithoutThem() {
		assertThatThrownBy(() -> {
			try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
				.web(WebApplicationType.NONE)
				.profiles("prod")
				.run(
					"--cfrms.deployment.source-url=",
					"--cfrms.deployment.signing-secret=prod-secret-value",
					"--cfrms.accounts.initial-admin.username=config-test-admin",
					"--cfrms.accounts.initial-admin.password=config-test-only-fixture",
					"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
					"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
					"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
					"--spring.flyway.out-of-order=true"
				)) {
				// expected failure
			}
		})
			.hasStackTraceContaining("source-url");

		assertThatThrownBy(() -> {
			try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
				.web(WebApplicationType.NONE)
				.profiles("prod")
				.run(
					"--cfrms.deployment.source-url=https://github.com/cfrms/wrms",
					"--cfrms.deployment.signing-secret=",
					"--cfrms.accounts.initial-admin.username=config-test-admin",
					"--cfrms.accounts.initial-admin.password=config-test-only-fixture",
					"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
					"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
					"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
					"--spring.flyway.out-of-order=true"
				)) {
				// expected failure
			}
		})
			.hasStackTraceContaining("signing-secret");

		try (ConfigurableApplicationContext localCtx = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("local")
			.run(
				"--cfrms.deployment.source-url=",
				"--cfrms.deployment.signing-secret=",
				"--cfrms.accounts.initial-admin.username=config-test-admin",
				"--cfrms.accounts.initial-admin.password=config-test-only-fixture",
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
		if (role.expectedClientType() == ClientType.MOBILE) {
			builder.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0");
		}
		return builder;
	}

	private static void assertNoSecretsLeaked(String rawJson) {
		assertThat(rawJson).doesNotContain("test-only-signing-secret");
		assertThat(rawJson).doesNotContain("signingSecret");
		assertThat(rawJson).doesNotContain("signing_secret");
		assertThat(rawJson).doesNotContain("webhook_signing_secret");
		assertThat(rawJson).doesNotContain("geocoding");
		assertThat(rawJson).doesNotContain("CFRMS_GOOGLE_MAPS_GEOCODING_API_KEY");
		assertThat(rawJson).doesNotContain("CFRMS_GOOGLE_MAPS_WEB_API_KEY");
	}
}
