package com.cfrms.api.core.error;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Writes {@link ApiError} for unauthenticated requests (AD-27 rule 10).
 */
@Component
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ApiErrorResponseWriter writer;

	public ApiAuthenticationEntryPoint(ApiErrorResponseWriter writer) {
		this.writer = writer;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		writer.write(response, ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
	}
}
