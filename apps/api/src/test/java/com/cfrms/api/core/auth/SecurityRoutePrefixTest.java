package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SecurityRoutePrefixTest {

	@Test
	void everyAllowedPrefixMatchesExactlyOnePrefix() {
		for (String prefix : SecurityConfiguration.ALLOWED_PREFIXES) {
			assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix(prefix)).isTrue();
			assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix(prefix + "/sample")).isTrue();
			assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix(prefix + "/nested/123")).isTrue();
		}
	}

	@Test
	void unprefixedOrLookalikeRoutesFailPrefixCheck() {
		assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix("/api/v1/rogue")).isFalse();
		assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix("/api/v1/health-report")).isFalse();
		assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix("/api/v1/files-extra")).isFalse();
		assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix("/other/admin")).isFalse();
		assertThat(SecurityConfiguration.belongsToSingleAllowedPrefix("")).isFalse();
	}
}
