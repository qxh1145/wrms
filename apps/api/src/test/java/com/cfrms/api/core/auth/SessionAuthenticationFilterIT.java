package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.db.ReadOnlyTransactionFilter;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class, GuardProbeControllers.class })
@SpringBootTest
@AutoConfigureMockMvc
class SessionAuthenticationFilterIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private SessionService sessionService;

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private SessionAuthenticationFilter sessionAuthenticationFilter;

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
	void filterOrderingAndRegistrationMatchAd27Rule5() {
		FilterRegistrationBean<?> registration = filterRegistrationBeans.stream()
			.filter(bean -> bean.getFilter() == sessionAuthenticationFilter)
			.findFirst()
			.orElseThrow();
		assertThat(registration.isEnabled()).isFalse();

		List<Filter> filters = securityFilterChain.getFilters();
		int sessionIdx = indexOf(filters, SessionAuthenticationFilter.class);
		int authzIdx = indexOf(filters, AuthorizationFilter.class);
		int readOnlyIdx = indexOf(filters, ReadOnlyTransactionFilter.class);

		assertThat(sessionIdx).isGreaterThanOrEqualTo(0);
		assertThat(authzIdx).isGreaterThan(sessionIdx);
		assertThat(readOnlyIdx).isGreaterThan(authzIdx);
	}

	@Test
	void webCookieUsesHttpOnlySecureSameSiteStrictAndRequiresXClientOnNonGet() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);

		ResponseCookie cookie = sessionService.buildWebSessionCookie(session.rawToken());
		assertThat(cookie.isHttpOnly()).isTrue();
		assertThat(cookie.isSecure()).isTrue();
		assertThat(cookie.getSameSite()).isEqualTo("Strict");

		// GET, HEAD, and OPTIONS (safe HTTP methods) with Web cookie succeed without X-Client.
		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("WARD_OFFICER"));

		mockMvc.perform(head("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());

		mockMvc.perform(options("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());

		// Non-GET (POST) with Web cookie but missing X-Client is rejected.
		mockMvc.perform(post("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		// Non-GET (POST) with Web cookie and X-Client: web succeeds.
		mockMvc.perform(post("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken()))
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("WARD_OFFICER"));
	}

	@Test
	void miniAppAndMobileAuthenticateWithBearerToken() throws Exception {
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-r-1");
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		mockMvc.perform(get("/api/v1/resident/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mini_app"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("RESIDENT"));

		UUID assigneeId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		CreatedSession assigneeSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + assigneeSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", "0.1.0"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.role").value("TASK_ASSIGNEE"));
	}

	@Test
	void lockingUserOrDeletingSessionReturns401Immediately() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);

		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());

		// Lock user -> next request receives 401 immediately.
		authProbeSupport.lockUser(officerId, Instant.now());
		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
			.andExpect(jsonPath("$.message").value(ApiErrorMessages.UNAUTHENTICATED));

		// Fresh unlocked user whose session is deleted -> next request receives 401 immediately.
		UUID adminId = authProbeSupport.insertUser(Role.ADMIN);
		CreatedSession adminSession = authProbeSupport.createSession(adminId, Role.ADMIN);
		authProbeSupport.deleteSession(adminSession.sessionId());

		mockMvc.perform(get("/api/v1/admin/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), adminSession.rawToken())))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	@Test
	void expiredSessionReturns401() throws Exception {
		UUID assigneeId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		CreatedSession session = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);
		authProbeSupport.setSessionExpiresAt(session.sessionId(), Instant.now().minus(1, ChronoUnit.MINUTES));

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", "0.1.0"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	@Test
	void getRequestUpdatesLastActiveAtOutsideReadOnlyTransaction() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Instant oldActive = Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MILLIS);
		authProbeSupport.setSessionLastActiveAt(session.sessionId(), oldActive);

		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());

		Instant updatedActive = authProbeSupport.getSessionLastActiveAt(session.sessionId());
		assertThat(updatedActive).isAfter(oldActive);
	}

	@Test
	void wrongPlatformReturnsWrongPlatformCodeWithRightPlatformName() throws Exception {
		// Web user using Bearer token instead of Web cookie
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession officerSession = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);

		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + officerSession.rawToken()))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.WEB.wrongPlatformMessage()));

		// Mobile user declaring X-Client: web
		UUID assigneeId = authProbeSupport.insertUser(Role.TASK_ASSIGNEE);
		CreatedSession assigneeSession = authProbeSupport.createSession(assigneeId, Role.TASK_ASSIGNEE);

		mockMvc.perform(get("/api/v1/assignee/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + assigneeSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "web"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.MOBILE.wrongPlatformMessage()));

		// Resident declaring X-Client: mobile
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT, "zalo-wrong-plat");
		CreatedSession residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);

		mockMvc.perform(get("/api/v1/resident/__test-guard")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + residentSession.rawToken())
				.header(SessionAuthenticationFilter.CLIENT_HEADER, "mobile")
				.header("X-App-Version", "0.1.0"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.code").value("WRONG_PLATFORM"))
			.andExpect(jsonPath("$.message").value(ClientType.MINI_APP.wrongPlatformMessage()));
	}

	@Test
	void staleOrExpiredCookieDoesNotBlockAuthLoginRoutes() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession expired = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		authProbeSupport.setSessionExpiresAt(expired.sessionId(), Instant.now().minus(5, ChronoUnit.MINUTES));

		mockMvc.perform(post("/api/v1/auth/__test-login")
				.cookie(new Cookie(authProperties.cookieName(), expired.rawToken())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ok").value(true));

		mockMvc.perform(post("/api/v1/auth/__test-login")
				.cookie(new Cookie(authProperties.cookieName(), "stale-deleted-token")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ok").value(true));
	}

	@Test
	void getRequestThrottlesLastActiveAtWithinTouchIntervalAndCapsAtMaxLifetime() throws Exception {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		Instant initialActive = authProbeSupport.getSessionLastActiveAt(session.sessionId());

		// Within touch interval (< 1 minute): request succeeds and last_active_at is not rewritten.
		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());
		assertThat(authProbeSupport.getSessionLastActiveAt(session.sessionId())).isEqualTo(initialActive);

		// When older than touch interval and near max_expires_at: last_active_at updates and
		// sliding expires_at is capped at max_expires_at.
		Instant oldActive = Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MILLIS);
		Instant cappedMax = Instant.now().plus(30, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.MILLIS);
		authProbeSupport.setSessionLastActiveAt(session.sessionId(), oldActive);
		authProbeSupport.setSessionMaxExpiresAt(session.sessionId(), cappedMax);

		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isOk());

		assertThat(authProbeSupport.getSessionLastActiveAt(session.sessionId())).isAfter(oldActive);
		assertThat(authProbeSupport.getSessionExpiresAt(session.sessionId())).isEqualTo(cappedMax);

		// Once max_expires_at has passed, session is rejected even if expires_at is in the future.
		authProbeSupport.setSessionExpiresAt(session.sessionId(), Instant.now().plus(1, ChronoUnit.HOURS));
		authProbeSupport.setSessionMaxExpiresAt(session.sessionId(), Instant.now().minus(1, ChronoUnit.MINUTES));
		mockMvc.perform(get("/api/v1/officer/__test-guard")
				.cookie(new Cookie(authProperties.cookieName(), session.rawToken())))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

	@Test
	void targetedTouchNeverResurrectsOldTokenHashAfterRotation() {
		UUID officerId = authProbeSupport.insertUser(Role.WARD_OFFICER);
		CreatedSession session = authProbeSupport.createSession(officerId, Role.WARD_OFFICER);
		String oldHash = SessionService.hashToken(session.rawToken());

		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		String rotatedRawToken = tx.execute(status -> sessionService.rotateSessionToken(session.sessionId()));
		assertThat(rotatedRawToken).isNotBlank().isNotEqualTo(session.rawToken());
		String rotatedHash = SessionService.hashToken(rotatedRawToken);

		// A stale concurrent touch computed with the old token hash must update 0 rows and keep rotatedHash.
		Integer touched = tx.execute(status -> sessionRepository.touchIfTokenMatches(
			session.sessionId(),
			oldHash,
			Instant.now(),
			Instant.now().plus(4, ChronoUnit.HOURS)
		));
		assertThat(touched).isZero();
		assertThat(authProbeSupport.getSessionTokenHash(session.sessionId())).isEqualTo(rotatedHash);

		// Rotating or verifying a missing session throws 401 UNAUTHENTICATED.
		UUID missingSessionId = UUID.randomUUID();
		assertThatThrownBy(() -> tx.executeWithoutResult(status -> sessionService.rotateSessionToken(missingSessionId)))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
		assertThatThrownBy(() -> tx.executeWithoutResult(status -> sessionService.requireSessionExists(missingSessionId)))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNAUTHENTICATED);
	}

	private static int indexOf(List<Filter> filters, Class<?> filterClass) {
		for (int i = 0; i < filters.size(); i++) {
			if (filterClass.isInstance(filters.get(i))) {
				return i;
			}
		}
		return -1;
	}
}
