package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapStylePropertiesTest {

	@Test
	void blankOrMissingStyleUrlIsOmittedFromProjection() {
		assertThat(new MapStyleProperties(null).mapStyleUrlOrNull()).isNull();
		assertThat(new MapStyleProperties("   ").mapStyleUrlOrNull()).isNull();
		assertThat(new MapStyleProperties("  https://maps.example.test/map/style.json  ").mapStyleUrlOrNull())
			.isEqualTo("https://maps.example.test/map/style.json");
	}
}
