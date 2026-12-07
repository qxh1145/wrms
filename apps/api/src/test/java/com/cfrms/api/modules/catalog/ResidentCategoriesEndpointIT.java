package com.cfrms.api.modules.catalog;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.settings.MobileAppVersionFilter;

import jakarta.servlet.http.Cookie;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class ResidentCategoriesEndpointIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void cleanAuth() {
		jdbcTemplate.update("DELETE FROM image");
		authProbeSupport.cleanAuthTables();
	}

	@Test
	void residentReceivesFiveDomainsSixteenCategoriesAndPilotMarkerAndExcludesHiddenRows() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT);
		CreatedSession session = authProbeSupport.createSession(residentId, Role.RESIDENT);

		mockMvc.perform(authenticatedGet(Role.RESIDENT, session))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.domains", hasSize(5)))
			.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].id").isNotEmpty())
			.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].name").value(org.hamcrest.Matchers.contains("Rác và vệ sinh môi trường")))
			.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].pilot").value(org.hamcrest.Matchers.contains(true)))
			.andExpect(jsonPath("$.domains[?(@.code == 'O_NHIEM_NUOC')].pilot").value(org.hamcrest.Matchers.contains(false)))
			.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].categories[*]", hasSize(4)))
			.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].categories[?(@.code == 'RAC_TON_DONG')].name").value(org.hamcrest.Matchers.contains("Rác tồn đọng")))
			.andExpect(jsonPath("$.domains[*].categories[*]", hasSize(16)));

		try {
			jdbcTemplate.update("UPDATE category SET hidden_at = now() WHERE code = 'XAC_DONG_VAT'");
			jdbcTemplate.update("UPDATE domain SET hidden_at = now() WHERE code = 'TIENG_ON'");

			mockMvc.perform(authenticatedGet(Role.RESIDENT, session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.domains", hasSize(4)))
				.andExpect(jsonPath("$.domains[?(@.code == 'TIENG_ON')]").isEmpty())
				.andExpect(jsonPath("$.domains[?(@.code == 'RAC_VE_SINH')].categories[*]", hasSize(3)));
		}
		finally {
			jdbcTemplate.update("UPDATE category SET hidden_at = NULL WHERE code = 'XAC_DONG_VAT'");
			jdbcTemplate.update("UPDATE domain SET hidden_at = NULL WHERE code = 'TIENG_ON'");
		}
	}

	@Test
	void rejectsUnauthenticatedWith401AndNonResidentRolesWith403() throws Exception {
		mockMvc.perform(get("/api/v1/resident/categories"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		for (Role role : new Role[] { Role.TASK_ASSIGNEE, Role.WARD_OFFICER, Role.WARD_LEADER, Role.ADMIN }) {
			UUID userId = authProbeSupport.insertUser(role);
			CreatedSession session = authProbeSupport.createSession(userId, role);
			mockMvc.perform(authenticatedGet(role, session))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		}
	}

	private MockHttpServletRequestBuilder authenticatedGet(Role role, CreatedSession session) {
		ClientType client = role.expectedClientType();
		MockHttpServletRequestBuilder builder = get("/api/v1/resident/categories")
			.header(SessionAuthenticationFilter.CLIENT_HEADER, client.wireValue());
		if (client == ClientType.WEB) {
			return builder.cookie(new Cookie(authProperties.cookieName(), session.rawToken()));
		}
		if (client == ClientType.MOBILE) {
			builder.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0");
		}
		return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken());
	}
}
