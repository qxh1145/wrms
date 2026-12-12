package com.cfrms.api.core.pagination;

import java.util.List;
import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Standard 1-based paginated response envelope shared by list endpoints.
 *
 * @param <T> row item DTO type
 */
@Schema(description = "Standard paginated result envelope")
public record PageResult<T>(
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1", description = "Current 1-based page number")
		int page,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1", description = "Requested page size")
		int pageSize,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Page items")
		List<T> items,
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, minimum = "0", description = "Total matching items")
		long total) {

	public PageResult {
		if (page < 1) {
			throw new IllegalArgumentException("page must be >= 1");
		}
		if (pageSize < 1) {
			throw new IllegalArgumentException("pageSize must be >= 1");
		}
		if (total < 0) {
			throw new IllegalArgumentException("total must be >= 0");
		}
		items = List.copyOf(Objects.requireNonNull(items, "items"));
	}
}
