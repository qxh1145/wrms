package com.cfrms.api.core.logging;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Assigns a per-request correlation ID into SLF4J {@link MDC} and {@code X-Request-Id}
 * response header, and emits a sanitized access log line without query parameters,
 * tokens, coordinates, descriptions, or phone numbers (AD-22 rule 4).
 */
@Component
public class RequestIdLoggingFilter extends OncePerRequestFilter {

	public static final String REQUEST_ID_HEADER = "X-Request-Id";
	public static final String MDC_REQUEST_ID_KEY = "requestId";

	private static final Logger log = LoggerFactory.getLogger(RequestIdLoggingFilter.class);
	private static final Pattern SAFE_REQUEST_ID = Pattern.compile("^[A-Za-z0-9._-]{8,64}$");

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String requestId = resolveOrGenerateRequestId(request.getHeader(REQUEST_ID_HEADER));
		long startNanos = System.nanoTime();
		MDC.put(MDC_REQUEST_ID_KEY, requestId);
		response.setHeader(REQUEST_ID_HEADER, requestId);
		boolean uncaughtException = false;
		try {
			filterChain.doFilter(request, response);
		}
		catch (RuntimeException | Error | IOException | ServletException ex) {
			uncaughtException = true;
			throw ex;
		}
		finally {
			long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
			int status = response.getStatus();
			if (uncaughtException && status < 400) {
				status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
			}
			// Never log query strings (which carry signed /files params), headers, or request bodies.
			log.info(
				"http_request method={} path={} status={} durationMs={}",
				sanitizeToken(request.getMethod()),
				sanitizePath(request.getRequestURI()),
				status,
				durationMs
			);
			MDC.remove(MDC_REQUEST_ID_KEY);
		}
	}

	private static String resolveOrGenerateRequestId(String headerValue) {
		if (headerValue != null) {
			String trimmed = headerValue.trim();
			if (SAFE_REQUEST_ID.matcher(trimmed).matches()) {
				return trimmed;
			}
		}
		return UUID.randomUUID().toString();
	}

	private static String sanitizePath(String uri) {
		if (uri == null || uri.isBlank()) {
			return "/";
		}
		int queryIndex = uri.indexOf('?');
		String pathOnly = queryIndex >= 0 ? uri.substring(0, queryIndex) : uri;
		return stripControlChars(pathOnly);
	}

	private static String sanitizeToken(String value) {
		if (value == null || value.isBlank()) {
			return "UNKNOWN";
		}
		return stripControlChars(value.trim());
	}

	private static String stripControlChars(String input) {
		StringBuilder sb = new StringBuilder(input.length());
		for (int i = 0; i < input.length(); i++) {
			char ch = input.charAt(i);
			if (ch >= 0x20 && ch != 0x7F) {
				sb.append(ch);
			}
		}
		return sb.toString();
	}
}
