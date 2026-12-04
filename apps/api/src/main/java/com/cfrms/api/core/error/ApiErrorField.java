package com.cfrms.api.core.error;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Field-level validation error. {@code message} is Vietnamese text written by the server.
 * OpenAPI schema is driven by these annotations (no hand-duplicated schema in OpenApiConfiguration).
 */
@Schema(name = "ApiErrorField", description = "Field-level validation error")
public record ApiErrorField(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, type = "string") String field,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, type = "string") String message) {
}
