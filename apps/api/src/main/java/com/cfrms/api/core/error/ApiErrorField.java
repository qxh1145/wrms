package com.cfrms.api.core.error;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Field-level validation error. {@code message} is Vietnamese text written by the server.
 */
@Schema(name = "ApiErrorField", description = "Field-level validation error")
public record ApiErrorField(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String field,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String message) {
}
