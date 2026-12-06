package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class SettingsStartupAndSeedIT {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private SettingsService settingsService;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcConnectionDetails jdbcConnectionDetails;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void initialStartupSeedsAllDefaultsAndRecordsSystemConfigHistoryEvent() throws Exception {
		Integer settingCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM setting", Integer.class);
		assertThat(settingCount).isEqualTo(SettingKey.values().length);

		Map<String, Object> historyRow = jdbcTemplate.queryForMap(
			"""
			SELECT scope, actor_type, actor_user_id, event_type, payload::text AS payload_text
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'
			ORDER BY occurred_at ASC
			LIMIT 1
			"""
		);
		assertThat(historyRow.get("scope")).isEqualTo("CONFIG");
		assertThat(historyRow.get("actor_type")).isEqualTo("SYSTEM");
		assertThat(historyRow.get("actor_user_id")).isNull();
		JsonNode payload = jsonMapper.readTree(historyRow.get("payload_text").toString());
		assertThat(payload.path("insertedCount").asInt()).isEqualTo(SettingKey.values().length);
	}

	@Test
	void restartInsertsOnlyMissingDefaultsAndPreservesAdminModifiedValues() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = '2.4.0' WHERE key = ?",
				SettingKey.MIN_MOBILE_APP_VERSION.key()
			);
			jdbcTemplate.update(
				"DELETE FROM setting WHERE key = ?",
				SettingKey.MAX_PHOTOS_PER_REPORT.key()
			);

			int eventsBefore = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'",
				Integer.class
			);

			Integer insertedOnRestart = tx.execute(status -> settingsService.synchronizeAndVerifyAtStartup());
			assertThat(insertedOnRestart).isEqualTo(1);
			assertThat(settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION)).isEqualTo("2.4.0");
			assertThat(settingsService.getString(SettingKey.MAX_PHOTOS_PER_REPORT)).isEqualTo("5");

			Integer eventsAfterFirstRestart = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'",
				Integer.class
			);
			assertThat(eventsAfterFirstRestart).isEqualTo(eventsBefore + 1);

			// Subsequent restart with zero missing defaults inserts 0 rows and leaves Admin override intact
			Integer insertedSecondRestart = tx.execute(status -> settingsService.synchronizeAndVerifyAtStartup());
			assertThat(insertedSecondRestart).isZero();
			assertThat(settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION)).isEqualTo("2.4.0");
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = '0.1.0' WHERE key = ?",
				SettingKey.MIN_MOBILE_APP_VERSION.key()
			);
		}
	}

	@Test
	void failsStartupAndNamesUnknownSettingKeyPresentInDatabase() {
		String unknownKey = "legacy_removed_threshold";
		jdbcTemplate.update(
			"INSERT INTO setting (key, value, value_type, updated_at) VALUES (?, '42', 'INTEGER', now())",
			unknownKey
		);
		try {
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(unknownKey);
		}
		finally {
			jdbcTemplate.update("DELETE FROM setting WHERE key = ?", unknownKey);
		}
	}

	@Test
	void failsStartupWhenDatabaseSettingValuesHaveInvalidFormats() {
		String originalVersion = settingsService.getString(SettingKey.MIN_MOBILE_APP_VERSION);
		String originalHolidays = settingsService.getString(SettingKey.HOLIDAYS);
		String originalUploadMb = settingsService.getString(SettingKey.MAX_UPLOAD_SIZE_MB);

		try {
			jdbcTemplate.update(
				"UPDATE setting SET value = 'not-semver' WHERE key = ?",
				SettingKey.MIN_MOBILE_APP_VERSION.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(SettingKey.MIN_MOBILE_APP_VERSION.key());
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalVersion, SettingKey.MIN_MOBILE_APP_VERSION.key()
			);

			jdbcTemplate.update(
				"UPDATE setting SET value = '{bad-json' WHERE key = ?",
				SettingKey.HOLIDAYS.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(SettingKey.HOLIDAYS.key());
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalHolidays, SettingKey.HOLIDAYS.key()
			);

			jdbcTemplate.update(
				"UPDATE setting SET value = '-5' WHERE key = ?",
				SettingKey.MAX_UPLOAD_SIZE_MB.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(SettingKey.MAX_UPLOAD_SIZE_MB.key());
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalUploadMb, SettingKey.MAX_UPLOAD_SIZE_MB.key()
			);

			jdbcTemplate.update(
				"UPDATE setting SET value = '22:00:00' WHERE key = ?",
				SettingKey.NIGHT_WINDOW_START.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(SettingKey.NIGHT_WINDOW_START.key());
			jdbcTemplate.update(
				"UPDATE setting SET value = '22:00' WHERE key = ?",
				SettingKey.NIGHT_WINDOW_START.key()
			);

			jdbcTemplate.update(
				"UPDATE setting SET value = '[\"2026-01-01\",\"2026-01-01\"]' WHERE key = ?",
				SettingKey.HOLIDAYS.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining("Duplicate ISO date");
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalHolidays, SettingKey.HOLIDAYS.key()
			);

			jdbcTemplate.update(
				"UPDATE setting SET value = '[\"2026-01-01\"]' WHERE key = ?",
				SettingKey.COMPENSATORY_WORKDAYS.key()
			);
			assertThatThrownBy(this::bootMinimalContext)
				.hasStackTraceContaining(SettingKey.HOLIDAYS.key())
				.hasStackTraceContaining(SettingKey.COMPENSATORY_WORKDAYS.key());
		}
		finally {
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalVersion, SettingKey.MIN_MOBILE_APP_VERSION.key()
			);
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalHolidays, SettingKey.HOLIDAYS.key()
			);
			jdbcTemplate.update(
				"UPDATE setting SET value = ? WHERE key = ?",
				originalUploadMb, SettingKey.MAX_UPLOAD_SIZE_MB.key()
			);
			jdbcTemplate.update(
				"UPDATE setting SET value = '22:00' WHERE key = ?",
				SettingKey.NIGHT_WINDOW_START.key()
			);
			jdbcTemplate.update(
				"UPDATE setting SET value = '[\"2026-08-22\"]' WHERE key = ?",
				SettingKey.COMPENSATORY_WORKDAYS.key()
			);
		}
	}

	private void bootMinimalContext() {
		try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
			.web(WebApplicationType.NONE)
			.profiles("local")
			.run(
				"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
				"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
				"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
				"--spring.flyway.out-of-order=true"
			)) {
			// should fail during SettingsStartupRunner
		}
	}
}
