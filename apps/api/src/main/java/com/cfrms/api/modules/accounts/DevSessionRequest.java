package com.cfrms.api.modules.accounts;

import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for local-only {@code POST /api/v1/auth/dev-session}.
 */
public record DevSessionRequest(
		@NotNull(message = "Vai trò không được để trống.") Role role,
		ClientType clientType) {
}
