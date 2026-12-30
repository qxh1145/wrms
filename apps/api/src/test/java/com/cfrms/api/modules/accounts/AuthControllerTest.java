package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletResponse;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientIpResolver;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.LoginRateLimiter;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionService;

class AuthControllerTest {

	@Test
	void logoutClearsSessionCookieEvenWhenServerSideRevocationThrows() {
		WebLoginUseCase webLoginUseCase = mock(WebLoginUseCase.class);
		WebLogoutUseCase webLogoutUseCase = mock(WebLogoutUseCase.class);
		ZaloLoginUseCase zaloLoginUseCase = mock(ZaloLoginUseCase.class);
		ClientIpResolver clientIpResolver = mock(ClientIpResolver.class);
		LoginRateLimiter loginRateLimiter = mock(LoginRateLimiter.class);
		SessionService sessionService = mock(SessionService.class);

		AuthenticatedActor actor = new AuthenticatedActor(
			UUID.randomUUID(), Role.ADMIN, ClientType.WEB, UUID.randomUUID()
		);
		ResponseCookie clearedCookie = ResponseCookie.from("cfrms_session", "")
			.httpOnly(true)
			.secure(true)
			.sameSite("Strict")
			.path("/")
			.maxAge(0)
			.build();
		when(sessionService.buildClearedWebSessionCookie()).thenReturn(clearedCookie);
		doThrow(new IllegalStateException("Simulated session store failure"))
			.when(webLogoutUseCase)
			.logout(actor, null);

		AuthController controller = new AuthController(
			webLoginUseCase, webLogoutUseCase, zaloLoginUseCase, clientIpResolver, loginRateLimiter, sessionService
		);
		MockHttpServletResponse response = new MockHttpServletResponse();

		assertThatThrownBy(() -> controller.logout(actor, null, response))
			.isInstanceOf(IllegalStateException.class);

		String setCookie = response.getHeader(HttpHeaders.SET_COOKIE);
		assertThat(setCookie)
			.contains("cfrms_session=")
			.contains("Max-Age=0")
			.contains("HttpOnly")
			.contains("Secure")
			.contains("SameSite=Strict");
	}
}
