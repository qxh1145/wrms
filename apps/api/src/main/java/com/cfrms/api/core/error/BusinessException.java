package com.cfrms.api.core.error;

import java.util.List;

/**
 * Root unchecked business exception. Always rolls back the calling use case (AD-27 rule 6).
 * Modules throw this with a Vietnamese {@code message} and an {@link ApiErrorCode}.
 */
public class BusinessException extends RuntimeException {

	private final ApiErrorCode code;
	private final List<ApiErrorField> fields;

	public BusinessException(ApiErrorCode code, String message) {
		this(code, message, null);
	}

	public BusinessException(ApiErrorCode code, String message, List<ApiErrorField> fields) {
		super(message);
		this.code = code;
		this.fields = (fields == null || fields.isEmpty()) ? null : List.copyOf(fields);
	}

	public ApiErrorCode getCode() {
		return code;
	}

	public List<ApiErrorField> getFields() {
		return fields;
	}
}
