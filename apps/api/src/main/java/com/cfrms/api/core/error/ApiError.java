package com.cfrms.api.core.error;

import java.util.List;

/**
 * Sole public API error body (AD-27 rule 10). Absent {@code fields} is serialized as
 * {@code null}, not an empty array.
 */
public record ApiError(ApiErrorCode code, String message, List<ApiErrorField> fields) {

	public ApiError {
		fields = (fields == null || fields.isEmpty()) ? null : List.copyOf(fields);
	}

	public static ApiError of(ApiErrorCode code, String message) {
		return new ApiError(code, message, null);
	}

	public static ApiError of(ApiErrorCode code, String message, List<ApiErrorField> fields) {
		return new ApiError(code, message, fields);
	}
}
