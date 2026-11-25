package com.cfrms.api.core.error;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Writes {@link ApiError} for authenticated-but-forbidden requests (AD-27 rule 10).
 */
@Component
public class ApiAccessDeniedHandler implements AccessDeniedHandler {

	private final ApiErrorResponseWriter writer;

	public ApiAccessDeniedHandler(ApiErrorResponseWriter writer) {
		this.writer = writer;
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException accessDeniedException) throws IOException {
		writer.write(response, ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
	}
}
