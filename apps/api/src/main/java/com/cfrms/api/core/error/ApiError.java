package com.cfrms.api.core.error;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Sole public API error body (AD-27 rule 10). Absent {@code fields} is serialized as
 * {@code null}, not an empty array.
 */
@Schema(name = "ApiError", description = "Unified API error body")
public record ApiError(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) ApiErrorCode code,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String message,
		@Schema(nullable = true, description = "Validation field errors; null when absent")
		List<ApiErrorField> fields) {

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
