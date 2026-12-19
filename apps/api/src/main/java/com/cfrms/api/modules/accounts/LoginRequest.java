package com.cfrms.api.modules.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Username/password login payload for web and mobile staff clients (Stories 1.3, 1.6).
 */
@Schema(name = "LoginRequest", description = "Username and password login request for web or mobile staff clients")
public record LoginRequest(
		@NotBlank(message = "Vui lòng nhập tên đăng nhập.")
		@Size(max = 100, message = "Tên đăng nhập tối đa 100 ký tự.")
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Account username")
		String username,
		@NotBlank(message = "Vui lòng nhập mật khẩu.")
		@Size(max = 256, message = "Mật khẩu tối đa 256 ký tự.")
		@Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Account password")
		String password) {

	@Override
	public String toString() {
		return "LoginRequest[username=" + username + ", password=[REDACTED]]";
	}
}
