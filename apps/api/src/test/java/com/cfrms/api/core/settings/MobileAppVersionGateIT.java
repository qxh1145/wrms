package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.GuardProbeControllers;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;

import jakarta.servlet.Filter;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class MobileAppVersionGateIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private MobileAppVersionFilter mobileAppVersionFilter;

	@Autowired
	private List<FilterRegistrationBean<?>> filterRegistrationBeans;

	@Autowired
	@Qualifier("securityFilterChain")
	private SecurityFilterChain securityFilterChain;

	@BeforeEach
	void setup() {
		authProbeSupport.cleanAuthTables();
		jdbcTemplate.update(
			"UPDATE setting SET value = '1.5.0' WHERE key = ?",
			SettingKey.MIN_MOBILE_APP_VERSION.key()
		);
	}

	@AfterEach
	void restoreDefaultMinVersion() {
		jdbcTemplate.update(
			"UPDATE setting SET value = '0.1.0' WHERE key = ?",
			SettingKey.MIN_MOBILE_APP_VERSION.key()
		);
	}

	@Test
	void filterIsDisabledAtServletLevelAndRegisteredInsideSecurityChain() {
		FilterRegistrationBean<?> registration = filterRegistrationBeans.stream()
			.filter(bean -> bean.getFilter() == mobileAppVersionFilter)
			.findFirst()
			.orElseThrow();
		assertThat(registration.isEnabled()).isFalse();

		List<Filter> filters = securityFilterChain.getFilters();
		int sessionIdx = indexOf(filters, SessionAuthenticationFilter.class);
		int versionIdx = indexOf(filters, MobileAppVersionFilter.class);
		int authzIdx = indexOf(filters, AuthorizationFilter.class);
		assertThat(sessionIdx).isGreaterThanOrEqualTo(0);
		assertThat(versionIdx).isGreaterThan(sessionIdx).isLessThan(authzIdx);
	}

	@Test
	void rejectsMissingInvalidOrOutdatedMobileVersionWith426WhileKeepingHealthAndFilesExempt() throws Exception {
		UUID assigneeId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		CreatedSession session = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);

		// Missing X-App-Version on mobile requests must NOT bypass the 426 gate
		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile"))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken()))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		mockMvc.perform(post("/api/v1/auth/dev-session")
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"TASK_ASSIGNEE\"}"))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		// Invalid or outdated version -> 426 APP_VERSION_TOO_OLD
		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "invalid"))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "1.4.9"))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		mockMvc.perform(get("/api/v1/config")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0"))
			.andExpect(status().is(426))
			.andExpect(jsonPath("$.code").value("APP_VERSION_TOO_OLD"));

		// Exempt routes (/health and /files/**) must NOT trigger 426 even without or with outdated version
		mockMvc.perform(get("/api/v1/health")
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/health")
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile"))
			.andExpect(status().isOk());

		int filesStatus = mockMvc.perform(get("/api/v1/files/report-1.jpg")
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0"))
			.andReturn()
			.getResponse()
			.getStatus();
		assertThat(filesStatus).isNotEqualTo(426);

		// Equal (1.5.0) and numerically higher (1.10.0 > 1.5.0) pass
		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "1.5.0"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(MobileAppVersionFilter.CLIENT_HEADER, "mobile")
				.header(MobileAppVersionFilter.APP_VERSION_HEADER, "1.10.0"))
			.andExpect(status().isOk());
	}

	private static int indexOf(List<Filter> filters, Class<?> targetClass) {
		for (int i = 0; i < filters.size(); i++) {
			if (targetClass.isInstance(filters.get(i))) {
				return i;
			}
		}
		return -1;
	}
}
