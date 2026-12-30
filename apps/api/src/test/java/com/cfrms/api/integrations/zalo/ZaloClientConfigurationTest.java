package com.cfrms.api.integrations.zalo;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class ZaloClientConfigurationTest {

	@Test
	void requiresAppSecretOutsideLocalProfile() {
		ZaloProperties missingSecret = new ZaloProperties("https://graph.zalo.me", "   ");

		MockEnvironment demoEnv = new MockEnvironment().withProperty("dummy", "1");
		demoEnv.setActiveProfiles("demo");
		assertThatThrownBy(() -> ZaloClientConfiguration.validateAppSecretForActiveProfiles(missingSecret, demoEnv))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("cfrms.zalo.app-secret")
			.hasMessageContaining("CFRMS_ZALO_APP_SECRET");

		MockEnvironment prodEnv = new MockEnvironment();
		prodEnv.setActiveProfiles("prod");
		assertThatThrownBy(() -> ZaloClientConfiguration.validateAppSecretForActiveProfiles(missingSecret, prodEnv))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("CFRMS_ZALO_APP_SECRET");

		MockEnvironment defaultEnv = new MockEnvironment();
		assertThatThrownBy(() -> ZaloClientConfiguration.validateAppSecretForActiveProfiles(missingSecret, defaultEnv))
			.isInstanceOf(IllegalStateException.class);
	}

	@Test
	void allowsBlankSecretInLocalAndAcceptsConfiguredSecretOutsideLocal() {
		MockEnvironment localEnv = new MockEnvironment();
		localEnv.setActiveProfiles("local");
		assertThatCode(() -> ZaloClientConfiguration.validateAppSecretForActiveProfiles(
			new ZaloProperties("https://graph.zalo.me", ""),
			localEnv
		)).doesNotThrowAnyException();

		MockEnvironment prodEnv = new MockEnvironment();
		prodEnv.setActiveProfiles("prod");
		assertThatCode(() -> ZaloClientConfiguration.validateAppSecretForActiveProfiles(
			new ZaloProperties("https://graph.zalo.me", "configured-secret"),
			prodEnv
		)).doesNotThrowAnyException();
	}
}
