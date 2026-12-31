package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ResidentPhoneSourceTest {

	@Test
	void blankDefaultsToZaloAndParsingIsCaseInsensitive() {
		assertThat(ResidentPhoneSource.parse(null)).isEqualTo(ResidentPhoneSource.ZALO);
		assertThat(ResidentPhoneSource.parse("  ")).isEqualTo(ResidentPhoneSource.ZALO);
		assertThat(ResidentPhoneSource.parse("zalo")).isEqualTo(ResidentPhoneSource.ZALO);
		assertThat(new DeploymentConfigProperties("https://example.com", "abc", "secret", null)
			.resolvedResidentPhoneSource()).isEqualTo(ResidentPhoneSource.ZALO);
	}

	@Test
	void selfEntryAndUnknownValuesFailClosed() {
		assertThatThrownBy(() -> ResidentPhoneSource.parse("SELF_ENTRY"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("SELF_ENTRY");
		assertThatThrownBy(() -> ResidentPhoneSource.parse("SMS"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("CFRMS_RESIDENT_PHONE_SOURCE");
	}
}
