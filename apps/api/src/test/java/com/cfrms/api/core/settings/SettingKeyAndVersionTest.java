package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class SettingKeyAndVersionTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void comparesSemanticVersionsNumerically() {
		SemverVersion v10 = SemverVersion.parse("1.10.0").orElseThrow();
		SemverVersion v2 = SemverVersion.parse("1.2.9").orElseThrow();
		SemverVersion min = SemverVersion.parse("1.0.0").orElseThrow();
		SemverVersion older = SemverVersion.parse("0.9.9").orElseThrow();

		assertThat(v10).isGreaterThan(v2);
		assertThat(v2).isGreaterThan(min);
		assertThat(older).isLessThan(min);
		assertThat(SemverVersion.parse("1.0")).isEmpty();
		assertThat(SemverVersion.parse("invalid")).isEmpty();
		assertThat(SemverVersion.parse("")).isEmpty();
	}

	@Test
	void everySeedSettingMatchesAnEnumConstantAndValueType() throws Exception {
		ClassPathResource resource = new ClassPathResource("config/seed/settings-default.json");
		try (InputStream in = resource.getInputStream()) {
			List<Map<String, String>> rows = jsonMapper.readValue(in, new TypeReference<>() {
			});
			assertThat(rows).hasSize(SettingKey.values().length);
			for (Map<String, String> row : rows) {
				SettingKey key = SettingKey.fromKey(row.get("key")).orElseThrow();
				assertThat(SettingValueType.valueOf(row.get("valueType"))).isEqualTo(key.valueType());
			}
		}
	}
}
