package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapsClientPropertiesTest {

	@Test
	void blankOrMissingKeyIsOmittedFromProjection() {
		assertThat(new MapsClientProperties(null).miniAppBrowserKeyOrNull()).isNull();
		assertThat(new MapsClientProperties("   ").miniAppBrowserKeyOrNull()).isNull();
		assertThat(new MapsClientProperties("  browser-key  ").miniAppBrowserKeyOrNull()).isEqualTo("browser-key");
	}
}
