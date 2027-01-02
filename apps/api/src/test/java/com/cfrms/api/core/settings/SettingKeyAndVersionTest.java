package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.unit.DataSize;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class SettingKeyAndVersionTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void comparesSemanticVersionsNumerically() {
		SemverVersion v10 = SemverVersion.parse("1.10.0").orElseThrow();
		SemverVersion v2 = SemverVersion.parse("1.2.9").orElseThrow();
		SemverVersion min = SemverVersion.parse("0.1.0").orElseThrow();
		SemverVersion older = SemverVersion.parse("0.0.9").orElseThrow();

		assertThat(v10).isGreaterThan(v2);
		assertThat(v2).isGreaterThan(min);
		assertThat(older).isLessThan(min);
		assertThat(SemverVersion.parse("1.0")).isEmpty();
		assertThat(SemverVersion.parse("invalid")).isEmpty();
		assertThat(SemverVersion.parse("")).isEmpty();
	}

	@Test
	void everySeedSettingMatchesAnEnumConstantAndContainsNoSecrets() throws Exception {
		ClassPathResource resource = new ClassPathResource("config/seed/settings-default.json");
		try (InputStream in = resource.getInputStream()) {
			List<Map<String, String>> rows = jsonMapper.readValue(in, new TypeReference<>() {
			});
			assertThat(rows).hasSize(SettingKey.values().length);
			for (Map<String, String> row : rows) {
				String keyName = row.get("key");
				assertThat(keyName).doesNotContain("secret").doesNotContain("password");
				SettingKey key = SettingKey.fromKey(keyName).orElseThrow();
				assertThat(SettingValueType.valueOf(row.get("valueType"))).isEqualTo(key.valueType());
			}
			Map<String, String> byKey = rows.stream()
				.collect(Collectors.toMap(r -> r.get("key"), r -> r.get("value")));
			assertThat(byKey.get("min_mobile_app_version")).isEqualTo("0.1.0");
			List<LocalDate> holidays = jsonMapper.readValue(byKey.get("holidays"), new TypeReference<List<String>>() {
			}).stream().map(LocalDate::parse).toList();
			assertThat(holidays).anyMatch(d -> d.getYear() == 2026).anyMatch(d -> d.getYear() == 2027);
			assertThat(holidays).contains(LocalDate.of(2026, 2, 16), LocalDate.of(2026, 4, 27), LocalDate.of(2027, 2, 8));
			assertThat(byKey.get("compensatory_workdays")).contains("2026-08-22");
			assertThat(byKey.get("hidden_data_retention_days")).isEqualTo("90");
			assertThat(byKey.get("consent_version")).isEqualTo("1");
			assertThat(byKey.get("consent_text"))
				.isNotBlank()
				.contains(byKey.get("hidden_data_retention_days") + " ngày")
				.contains(byKey.get("retention_years") + " năm")
				.doesNotContain("24 tháng")
				.doesNotContain("đặt trong setting");
		}
	}

	@Test
	void resolvesMaxUploadSizeMbFromMultipartLimits() {
		assertThat(SettingsService.resolveMaxUploadSizeMb(DataSize.ofMegabytes(25), DataSize.ofMegabytes(25)))
			.isEqualTo(25);
		assertThat(SettingsService.resolveMaxUploadSizeMb(DataSize.ofMegabytes(50), DataSize.ofMegabytes(30)))
			.isEqualTo(30);
		assertThat(SettingsService.resolveMaxUploadSizeMb(DataSize.ofMegabytes(10), DataSize.ofBytes(-1)))
			.isEqualTo(10);
		assertThat(SettingsService.resolveMaxUploadSizeMb(DataSize.ofBytes(-1), DataSize.ofBytes(-1)))
			.isEqualTo(100);
		assertThatThrownBy(() -> SettingsService.resolveMaxUploadSizeMb(DataSize.ofKilobytes(512), DataSize.ofMegabytes(25)))
			.isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> SettingsService.resolveMaxUploadSizeMb(DataSize.ofBytes(0), DataSize.ofMegabytes(25)))
			.isInstanceOf(IllegalStateException.class);
	}
}
