package com.cfrms.api.core.error;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/**
 * Single writer for {@link ApiError} JSON bodies (AD-27 rule 10). Used by MVC advice,
 * the servlet {@code /error} controller, and Spring Security entry points.
 * Injects Boot's primary (strict) {@link JsonMapper} so security-path errors match MVC.
 */
@Component
public class ApiErrorResponseWriter {

	private final JsonMapper jsonMapper;

	public ApiErrorResponseWriter(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public ResponseEntity<ApiError> toResponseEntity(ApiErrorCode code, String message) {
		return toResponseEntity(code.getHttpStatus(), code, message, null);
	}

	public ResponseEntity<ApiError> toResponseEntity(ApiErrorCode code, String message,
			List<ApiErrorField> fields) {
		return toResponseEntity(code.getHttpStatus(), code, message, fields);
	}

	/**
	 * Writes an ApiError while preserving an explicit HTTP status (servlet error dispatch).
	 */
	public ResponseEntity<ApiError> toResponseEntity(HttpStatusCode status, ApiErrorCode code, String message) {
		return toResponseEntity(status, code, message, null);
	}

	public ResponseEntity<ApiError> toResponseEntity(HttpStatusCode status, ApiErrorCode code, String message,
			List<ApiErrorField> fields) {
		return ResponseEntity.status(status)
			.contentType(MediaType.APPLICATION_JSON)
			.body(ApiError.of(code, message, fields));
	}

	public ResponseEntity<ApiError> toResponseEntity(ApiError error) {
		return toResponseEntity(error.code().getHttpStatus(), error);
	}

	public ResponseEntity<ApiError> toResponseEntity(HttpStatusCode status, ApiError error) {
		return ResponseEntity.status(status)
			.contentType(MediaType.APPLICATION_JSON)
			.body(error);
	}

	public ResponseEntity.BodyBuilder responseBuilder(HttpStatusCode status) {
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON);
	}

	public ResponseEntity<ApiError> withHeaders(HttpStatusCode status, HttpHeaders headers, ApiErrorCode code,
			String message) {
		ResponseEntity.BodyBuilder builder = responseBuilder(status);
		if (headers != null && !headers.isEmpty()) {
			builder.headers(headers);
		}
		return builder.body(ApiError.of(code, message));
	}

	public void write(HttpServletResponse response, ApiErrorCode code, String message) throws IOException {
		write(response, ApiError.of(code, message));
	}

	public void write(HttpServletResponse response, ApiError error) throws IOException {
		if (response.isCommitted()) {
			return;
		}
		response.resetBuffer();
		response.setStatus(error.code().getHttpStatusValue());
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		jsonMapper.writeValue(response.getOutputStream(), error);
		response.flushBuffer();
	}

	/**
	 * Preserves any valid HTTP error status in 400–599 (including codes absent from
	 * {@link HttpStatus}). Non-error / invalid values become 500.
	 */
	public static HttpStatusCode resolveHttpStatus(int statusCode) {
		if (statusCode >= 400 && statusCode <= 599) {
			return HttpStatusCode.valueOf(statusCode);
		}
		return HttpStatus.INTERNAL_SERVER_ERROR;
	}
}
