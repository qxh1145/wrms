package com.cfrms.api.core.storage;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response returned by {@code POST /api/v1/uploads} (Story 0.10 / AD-14 rule 1).
 */
@Schema(name = "UploadResponse", description = "Identifier of the validated and stored image upload")
public record UploadResponse(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID uploadId) {
}
