package com.cfrms.api.core.scope;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.error.ApiErrorMessages;

import jakarta.servlet.http.Cookie;

/**
 * Reusable row-scope integration test template (AD-2 rule 5, Story 0.7).
 * <p>
 * Feature epics should copy or extend these helpers in their own GET integration tests to
 * prove that out-of-scope rows are omitted from list queries and GET-by-ID returns 404.
 */
public abstract class AbstractScopeIntegrationTest {

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected AuthProbeSupport authProbeSupport;

	@Autowired
	protected AuthProperties authProperties;

	protected CreatedSession issueSessionFor(Role role) {
		UUID userId = authProbeSupport.insertUser(role);
		return authProbeSupport.createSession(userId, role);
	}

	protected ResultActions performScopedGet(String uri, CreatedSession session) throws Exception {
		if (session.clientType() == ClientType.WEB) {
			return mockMvc.perform(get(uri)
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue()));
		}
		var builder = get(uri)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
			.header(SessionAuthenticationFilter.CLIENT_HEADER, session.clientType().wireValue());
		if (session.clientType() == ClientType.MOBILE) {
			builder.header("X-App-Version", "0.1.0");
		}
		return mockMvc.perform(builder);
	}

	protected void assertOutOfScopeGetReturns404(String itemUri, CreatedSession session) throws Exception {
		performScopedGet(itemUri, session)
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.NOT_FOUND));
	}
}
