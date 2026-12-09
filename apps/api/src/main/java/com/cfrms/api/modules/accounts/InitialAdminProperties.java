package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Deployment-level bootstrap settings for the initial {@code ADMIN} account (Story 1.2, FR-3).
 * Never exposes the configured password in {@link #toString()}.
 */
@ConfigurationProperties(prefix = "cfrms.accounts.initial-admin")
public record InitialAdminProperties(
	String username,
	String password,
	String fullName
) {

	public static final String PROPERTY_USERNAME = "cfrms.accounts.initial-admin.username";
	public static final String ENV_USERNAME = "CFRMS_INITIAL_ADMIN_USERNAME";
	public static final String PROPERTY_PASSWORD = "cfrms.accounts.initial-admin.password";
	public static final String ENV_PASSWORD = "CFRMS_INITIAL_ADMIN_PASSWORD";
	public static final String DEFAULT_FULL_NAME = "Quản trị viên hệ thống";

	public InitialAdminProperties {
		username = username == null ? "" : username.trim();
		password = password == null ? "" : password;
		fullName = (fullName == null || fullName.isBlank()) ? DEFAULT_FULL_NAME : fullName.trim();
	}

	public List<String> missingRequiredConfigNames() {
		List<String> missing = new ArrayList<>();
		if (username.isBlank()) {
			missing.add(PROPERTY_USERNAME + " (" + ENV_USERNAME + ")");
		}
		if (password.isBlank()) {
			missing.add(PROPERTY_PASSWORD + " (" + ENV_PASSWORD + ")");
		}
		return List.copyOf(missing);
	}

	@Override
	public String toString() {
		return "InitialAdminProperties[username=" + username
			+ ", fullName=" + fullName
			+ ", password=[REDACTED]]";
	}
}
