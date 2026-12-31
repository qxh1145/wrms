package com.cfrms.api.core.error;

import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Technical API error codes shared across modules. Business-domain catalogs are added
 * by later stories; keep this enum for cross-cutting HTTP mappings (architecture Error convention).
 */
@Schema(name = "ApiErrorCode", description = "Technical API error code")
public enum ApiErrorCode {

	VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
	MALFORMED_REQUEST(HttpStatus.BAD_REQUEST),
	/** Generic client error when HTTP status has no dedicated code (status preserved separately). */
	CLIENT_ERROR(HttpStatus.BAD_REQUEST),
	UNAUTHENTICATED(HttpStatus.UNAUTHORIZED),
	FORBIDDEN(HttpStatus.FORBIDDEN),
	WRONG_PLATFORM(HttpStatus.FORBIDDEN),
	ACCOUNT_LOCKED(HttpStatus.FORBIDDEN),
	PASSWORD_CHANGE_REQUIRED(HttpStatus.FORBIDDEN),
	NOT_FOUND(HttpStatus.NOT_FOUND),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED),
	NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE),
	CONFLICT(HttpStatus.CONFLICT),
	ALREADY_EXISTS(HttpStatus.CONFLICT),
	UNIT_HAS_ASSIGNEES(HttpStatus.CONFLICT),
	PILOT_DOMAIN_PROTECTED(HttpStatus.CONFLICT),
	INVALID_STATE(HttpStatus.CONFLICT),
	CANNOT_LOCK_SELF(HttpStatus.CONFLICT),
	GROUP_MERGED(HttpStatus.CONFLICT),
	IDEMPOTENCY_KEY_REUSED(HttpStatus.CONFLICT),
	UPLOAD_EXPIRED(HttpStatus.CONFLICT),
	PAYLOAD_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE),
	UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE),
	APP_VERSION_TOO_OLD(HttpStatus.UPGRADE_REQUIRED),
	LOGIN_LOCKED(HttpStatus.TOO_MANY_REQUESTS),
	TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS),
	ZALO_PHONE_TOKEN_INVALID(HttpStatus.BAD_REQUEST),
	ZALO_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

	private final HttpStatus httpStatus;

	ApiErrorCode(HttpStatus httpStatus) {
		this.httpStatus = httpStatus;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}

	public int getHttpStatusValue() {
		return httpStatus.value();
	}
}
