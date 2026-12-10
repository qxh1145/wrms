package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InitialAdminPropertiesTest {

	@Test
	void toStringRedactsPasswordAndDefaultsFullName() {
		InitialAdminProperties props = new InitialAdminProperties(" admin01 ", "SuperSecret#9988", "  ");

		assertThat(props.username()).isEqualTo("admin01");
		assertThat(props.password()).isEqualTo("SuperSecret#9988");
		assertThat(props.fullName()).isEqualTo(InitialAdminProperties.DEFAULT_FULL_NAME);
		assertThat(props.toString())
			.contains("admin01")
			.contains("[REDACTED]")
			.doesNotContain("SuperSecret#9988");
		assertThat(props.missingRequiredConfigNames()).isEmpty();
	}

	@Test
	void reportsExactMissingConfigNamesWhenUsernameOrPasswordIsMissing() {
		InitialAdminProperties missingBoth = new InitialAdminProperties(null, "   ", null);
		assertThat(missingBoth.missingRequiredConfigNames()).containsExactly(
			InitialAdminProperties.PROPERTY_USERNAME + " (" + InitialAdminProperties.ENV_USERNAME + ")",
			InitialAdminProperties.PROPERTY_PASSWORD + " (" + InitialAdminProperties.ENV_PASSWORD + ")"
		);

		InitialAdminProperties missingPassword = new InitialAdminProperties("admin01", "", "Nguyễn Văn A");
		assertThat(missingPassword.fullName()).isEqualTo("Nguyễn Văn A");
		assertThat(missingPassword.missingRequiredConfigNames()).containsExactly(
			InitialAdminProperties.PROPERTY_PASSWORD + " (" + InitialAdminProperties.ENV_PASSWORD + ")"
		);
	}
}
