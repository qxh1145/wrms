package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientIpResolver;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.auth.SessionService;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.notification.NotificationService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Docker-free coverage for Story 1.6 mobile login/logout ownership rules.
 */
class MobileLoginLogoutUnitTest {

	private static final Instant FIXED_NOW = Instant.parse("2026-12-16T12:00:00Z");
	private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

	@Test
	void commitCreatesMobileSessionForTaskAssignee() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);

		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity(
			userId, Role.TASK_ASSIGNEE, null, null, "mobile.assignee", "Cán bộ Mobile"
		);
		CredentialSnapshot credential = new CredentialSnapshot(
			userId, "$argon2id$hash", false, 0, null
		);
		CreatedSession created = new CreatedSession(
			UUID.randomUUID(), "raw-mobile-token", ClientType.MOBILE, FIXED_NOW.plusSeconds(3600)
		);
		when(credentialService.findCredentialForUpdate(userId)).thenReturn(Optional.of(credential));
		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(sessionService.createSession(userId, Role.TASK_ASSIGNEE, ClientType.MOBILE)).thenReturn(created);

		WebLoginCommitUseCase commit = new WebLoginCommitUseCase(
			userRepository,
			credentialService,
			sessionService,
			mock(StaffUnitLookupReader.class),
			mock(StorageService.class),
			FIXED_CLOCK
		);

		WebLoginUseCase.Outcome outcome = commit.complete(
			userId, "$argon2id$hash", true, ClientType.MOBILE
		);

		assertThat(outcome).isInstanceOf(WebLoginUseCase.Outcome.Authenticated.class);
		WebLoginUseCase.Outcome.Authenticated authenticated =
			(WebLoginUseCase.Outcome.Authenticated) outcome;
		assertThat(authenticated.session().rawToken()).isEqualTo("raw-mobile-token");
		assertThat(authenticated.session().clientType()).isEqualTo(ClientType.MOBILE);
		verify(sessionService).createSession(userId, Role.TASK_ASSIGNEE, ClientType.MOBILE);
	}

	@Test
	void commitRejectsWebRoleOnMobileWithoutCreatingSession() {
		UserRepository userRepository = mock(UserRepository.class);
		CredentialService credentialService = mock(CredentialService.class);
		SessionService sessionService = mock(SessionService.class);

		UUID userId = UUID.randomUUID();
		UserEntity user = new UserEntity(
			userId, Role.WARD_OFFICER, null, null, "web.officer", "Cán bộ Web"
		);
		CredentialSnapshot credential = new CredentialSnapshot(
			userId, "$argon2id$hash", false, 0, null
		);
		when(credentialService.findCredentialForUpdate(userId)).thenReturn(Optional.of(credential));
		when(userRepository.findById(userId)).thenReturn(Optional.of(user));

		WebLoginCommitUseCase commit = new WebLoginCommitUseCase(
			userRepository,
			credentialService,
			sessionService,
			mock(StaffUnitLookupReader.class),
			mock(StorageService.class),
			FIXED_CLOCK
		);

		WebLoginUseCase.Outcome outcome = commit.complete(
			userId, "$argon2id$hash", true, ClientType.MOBILE
		);

		assertThat(outcome).isInstanceOf(WebLoginUseCase.Outcome.WrongPlatform.class);
		verify(sessionService, never()).createSession(any(), any(), any());
	}

	@Test
	void authControllerMobileLoginReturnsTokenWithoutSetCookie() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);

		UUID userId = UUID.randomUUID();
		CreatedSession session = new CreatedSession(
			UUID.randomUUID(), "bearer-token", ClientType.MOBILE, FIXED_NOW.plusSeconds(60)
		);
		MeResponse me = new MeResponse(userId, "assignee", "A", Role.TASK_ASSIGNEE, false, null, null, null, null, null, null, null, null, null);
		when(clientIpResolver.resolveRateLimitKey(any())).thenReturn("ip");
		when(webLoginUseCase.authenticate(any(), eq(ClientType.MOBILE)))
			.thenReturn(new WebLoginUseCase.Outcome.Authenticated(session, me));

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, mock(ZaloLoginUseCase.class), clientIpResolver, loginRateLimiter, sessionService
		);
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(SessionAuthenticationFilter.CLIENT_HEADER, "mobile");

		ResponseEntity<LoginResponse> response = controller.login(
			new LoginRequest("assignee", "secret"), request
		);

		assertThat(response.getStatusCode().value()).isEqualTo(200);
		assertThat(response.getHeaders().get(HttpHeaders.SET_COOKIE)).isNull();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().token()).isEqualTo("bearer-token");
		assertThat(response.getBody().user().role()).isEqualTo(Role.TASK_ASSIGNEE);
	}

	@Test
	void authControllerMobileWrongPlatformThrowsBusinessException() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);

		when(clientIpResolver.resolveRateLimitKey(any())).thenReturn("ip");
		when(webLoginUseCase.authenticate(any(), eq(ClientType.MOBILE)))
			.thenReturn(new WebLoginUseCase.Outcome.WrongPlatform(ClientType.WEB));

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, mock(ZaloLoginUseCase.class), clientIpResolver, loginRateLimiter, sessionService
		);
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(SessionAuthenticationFilter.CLIENT_HEADER, "mobile");

		assertThatThrownBy(() -> controller.login(new LoginRequest("officer", "secret"), request))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> {
				BusinessException business = (BusinessException) ex;
				assertThat(business.getCode()).isEqualTo(ApiErrorCode.WRONG_PLATFORM);
			});
	}

	@Test
	void logoutWithoutDeviceTokenOnlyRevokesSession() {
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		WebLogoutUseCase useCase = new WebLogoutUseCase(sessionService, notificationService);

		UUID sessionId = UUID.randomUUID();
		AuthenticatedActor actor = new AuthenticatedActor(
			UUID.randomUUID(), Role.TASK_ASSIGNEE, ClientType.MOBILE, sessionId
		);

		useCase.logout(actor, null);
		useCase.logout(actor, "   ");

		verify(sessionService, org.mockito.Mockito.times(2)).revokeSession(sessionId);
		verify(notificationService, never()).removeDeviceTokenIfOwned(any(), any());
	}

	@Test
	void logoutWithDeviceTokenDeletesOnlyWhenOwned() {
		SessionService sessionService = mock(SessionService.class);
		NotificationService notificationService = mock(NotificationService.class);
		WebLogoutUseCase useCase = new WebLogoutUseCase(sessionService, notificationService);

		UUID userId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();
		AuthenticatedActor actor = new AuthenticatedActor(
			userId, Role.TASK_ASSIGNEE, ClientType.MOBILE, sessionId
		);

		useCase.logout(actor, "fcm-token");

		verify(sessionService).revokeSession(sessionId);
		verify(notificationService).removeDeviceTokenIfOwned(userId, "fcm-token");
	}

	@Test
	void authControllerWebLoginOmitsBearerTokenAndSetsCookie() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);

		UUID userId = UUID.randomUUID();
		CreatedSession session = new CreatedSession(
			UUID.randomUUID(), "cookie-secret", ClientType.WEB, FIXED_NOW.plusSeconds(60)
		);
		MeResponse me = new MeResponse(userId, "officer", "O", Role.WARD_OFFICER, false, null, null, null, null, null, null, null, null, null);
		when(clientIpResolver.resolveRateLimitKey(any())).thenReturn("ip");
		when(webLoginUseCase.authenticate(any(), eq(ClientType.WEB)))
			.thenReturn(new WebLoginUseCase.Outcome.Authenticated(session, me));
		when(sessionService.buildWebSessionCookie("cookie-secret"))
			.thenReturn(org.springframework.http.ResponseCookie.from("cfrms_session", "cookie-secret").build());

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, mock(ZaloLoginUseCase.class), clientIpResolver, loginRateLimiter, sessionService
		);
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(SessionAuthenticationFilter.CLIENT_HEADER, "web");

		ResponseEntity<LoginResponse> response = controller.login(
			new LoginRequest("officer", "secret"), request
		);

		assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("cfrms_session=");
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().token()).isNull();
	}

	@Test
	void authControllerRejectsMiniAppAndUnknownClientOnPasswordLogin() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);
		when(clientIpResolver.resolveRateLimitKey(any())).thenReturn("ip");

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, mock(ZaloLoginUseCase.class), clientIpResolver, loginRateLimiter, sessionService
		);

		MockHttpServletRequest miniApp = new MockHttpServletRequest();
		miniApp.addHeader(SessionAuthenticationFilter.CLIENT_HEADER, "mini_app");
		assertThatThrownBy(() -> controller.login(new LoginRequest("u", "p"), miniApp))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getCode()).isEqualTo(ApiErrorCode.FORBIDDEN));

		MockHttpServletRequest unknown = new MockHttpServletRequest();
		unknown.addHeader(SessionAuthenticationFilter.CLIENT_HEADER, "desktop");
		assertThatThrownBy(() -> controller.login(new LoginRequest("u", "p"), unknown))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getCode()).isEqualTo(ApiErrorCode.FORBIDDEN));

		verify(webLoginUseCase, never()).authenticate(any(), any());
	}

	@Test
	void authControllerLogoutPassesOptionalDeviceToken() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);

		AuthenticatedActor actor = new AuthenticatedActor(
			UUID.randomUUID(), Role.TASK_ASSIGNEE, ClientType.MOBILE, UUID.randomUUID()
		);
		when(sessionService.buildClearedWebSessionCookie())
			.thenReturn(org.springframework.http.ResponseCookie.from("cfrms_session", "").maxAge(0).build());

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, mock(ZaloLoginUseCase.class), clientIpResolver, loginRateLimiter, sessionService
		);
		MockHttpServletResponse response = new MockHttpServletResponse();

		controller.logout(actor, new LogoutRequest("fcm-abc"), response);
		verify(webLogoutUseCase).logout(actor, "fcm-abc");

		controller.logout(actor, null, response);
		verify(webLogoutUseCase).logout(eq(actor), isNull());
	}
}
