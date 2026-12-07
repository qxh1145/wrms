package com.cfrms.api.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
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

import com.cfrms.api.ApiApplication;
import com.cfrms.api.TestcontainersConfiguration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CatalogStartupAndSeedIT {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private CatalogSeedUseCase catalogSeedUseCase;

	@Autowired
	private JdbcConnectionDetails jdbcConnectionDetails;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void initialStartupSeedsFiveDomainsSixteenCategoriesFiveUnitsAndRecordsHistoryEvent() throws Exception {
		List<Map<String, Object>> domains = jdbcTemplate.queryForList(
			"SELECT code, name, hidden_at FROM domain ORDER BY code"
		);
		assertThat(domains).hasSize(5);
		assertThat(domains).extracting(row -> row.get("code").toString())
			.containsExactlyInAnyOrder("RAC_VE_SINH", "O_NHIEM_NUOC", "KHONG_KHI_MUI", "TIENG_ON", "THOAT_NUOC");
		assertThat(domains).allSatisfy(row -> {
			String name = row.get("name").toString().toLowerCase();
			assertThat(name).doesNotContain("vỉa hè").doesNotContain("chiếu sáng");
			assertThat(row.get("hidden_at")).isNull();
		});

		Integer categoryCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM category", Integer.class);
		assertThat(categoryCount).isEqualTo(16);

		List<Map<String, Object>> units = jdbcTemplate.queryForList(
			"SELECT code, name, unit_type, mode, hidden_at FROM unit ORDER BY code"
		);
		assertThat(units).hasSize(5);
		assertThat(units).extracting(row -> row.get("code").toString())
			.containsExactlyInAnyOrder("KTHTDT", "VHXH", "TTCU", "TYT", "CA");
		assertThat(units).filteredOn(row -> "CA".equals(row.get("code")))
			.singleElement()
			.satisfies(ca -> {
				assertThat(ca.get("mode")).isEqualTo("EXTERNAL");
				assertThat(ca.get("unit_type")).isEqualTo("EXTERNAL_AGENCY");
			});
		assertThat(units).filteredOn(row -> !"CA".equals(row.get("code")))
			.allSatisfy(u -> assertThat(u.get("mode")).isEqualTo("IN_SYSTEM"));

		List<Map<String, Object>> events = jdbcTemplate.queryForList(
			"""
			SELECT scope, actor_type, actor_user_id, event_type, payload::text AS payload_text
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'
			ORDER BY occurred_at DESC
			"""
		);
		assertThat(events).isNotEmpty();
		boolean hasCatalogSeedCount = events.stream().anyMatch(ev -> {
			try {
				JsonNode payload = jsonMapper.readTree(ev.get("payload_text").toString());
				return "SYSTEM".equals(ev.get("actor_type"))
					&& ev.get("actor_user_id") == null
					&& payload.path("insertedCount").asInt() == 26;
			}
			catch (Exception ex) {
				return false;
			}
		});
		assertThat(hasCatalogSeedCount).isTrue();
	}

	@Test
	void restartInsertsOnlyMissingRowsAndPreservesEditedNamesAndHiddenAt() {
		String originalDomainName = jdbcTemplate.queryForObject(
			"SELECT name FROM domain WHERE code = 'TIENG_ON'", String.class
		);
		String originalCategoryName = jdbcTemplate.queryForObject(
			"SELECT name FROM category WHERE code = 'KARAOKE_LOA_KEO'", String.class
		);
		String originalUnitName = jdbcTemplate.queryForObject(
			"SELECT name FROM unit WHERE code = 'TYT'", String.class
		);

		try {
			jdbcTemplate.update(
				"UPDATE domain SET name = 'Tiếng ồn (đã sửa)', hidden_at = now() WHERE code = 'TIENG_ON'"
			);
			jdbcTemplate.update(
				"UPDATE category SET name = 'Loa kéo (đã sửa)', hidden_at = now() WHERE code = 'KARAOKE_LOA_KEO'"
			);
			jdbcTemplate.update(
				"UPDATE unit SET name = 'Trạm Y tế (đã sửa)', hidden_at = now() WHERE code = 'TYT'"
			);
			jdbcTemplate.update("DELETE FROM category WHERE code = 'XAC_DONG_VAT'");

			int eventsBefore = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'",
				Integer.class
			);

			int inserted = catalogSeedUseCase.synchronizeAndVerifyAtStartup();
			assertThat(inserted).isEqualTo(1);

			Map<String, Object> domainRow = jdbcTemplate.queryForMap(
				"SELECT name, hidden_at FROM domain WHERE code = 'TIENG_ON'"
			);
			assertThat(domainRow.get("name")).isEqualTo("Tiếng ồn (đã sửa)");
			assertThat(domainRow.get("hidden_at")).isNotNull();

			Map<String, Object> categoryRow = jdbcTemplate.queryForMap(
				"SELECT name, hidden_at FROM category WHERE code = 'KARAOKE_LOA_KEO'"
			);
			assertThat(categoryRow.get("name")).isEqualTo("Loa kéo (đã sửa)");
			assertThat(categoryRow.get("hidden_at")).isNotNull();

			Map<String, Object> unitRow = jdbcTemplate.queryForMap(
				"SELECT name, hidden_at FROM unit WHERE code = 'TYT'"
			);
			assertThat(unitRow.get("name")).isEqualTo("Trạm Y tế (đã sửa)");
			assertThat(unitRow.get("hidden_at")).isNotNull();

			Integer totalDomains = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM domain", Integer.class);
			Integer totalCategories = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM category", Integer.class);
			Integer totalUnits = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM unit", Integer.class);
			assertThat(totalDomains).isEqualTo(5);
			assertThat(totalCategories).isEqualTo(16);
			assertThat(totalUnits).isEqualTo(5);

			int eventsAfter = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'",
				Integer.class
			);
			assertThat(eventsAfter).isEqualTo(eventsBefore + 1);

			// Second restart with zero missing rows inserts nothing and writes no event
			assertThat(catalogSeedUseCase.synchronizeAndVerifyAtStartup()).isZero();
			int eventsAfterSecond = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM history_event WHERE scope = 'CONFIG' AND event_type = 'CONFIG_SEEDED'",
				Integer.class
			);
			assertThat(eventsAfterSecond).isEqualTo(eventsAfter);
		}
		finally {
			jdbcTemplate.update(
				"UPDATE domain SET name = ?, hidden_at = NULL WHERE code = 'TIENG_ON'",
				originalDomainName
			);
			jdbcTemplate.update(
				"UPDATE category SET name = ?, hidden_at = NULL WHERE code = 'KARAOKE_LOA_KEO'",
				originalCategoryName
			);
			jdbcTemplate.update(
				"UPDATE unit SET name = ?, hidden_at = NULL WHERE code = 'TYT'",
				originalUnitName
			);
		}
	}

	@Test
	void failsStartupWhenPilotDomainCodeIsUnknownOrBlank() {
		for (String badCode : new String[] { "UNKNOWN_DOMAIN", "   " }) {
			assertThatThrownBy(() -> {
				try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(ApiApplication.class)
					.web(WebApplicationType.NONE)
					.profiles("test")
					.run(
						"--cfrms.catalog.pilot-domain-code=" + badCode,
						"--spring.datasource.url=" + jdbcConnectionDetails.getJdbcUrl(),
						"--spring.datasource.username=" + jdbcConnectionDetails.getUsername(),
						"--spring.datasource.password=" + jdbcConnectionDetails.getPassword(),
						"--spring.flyway.out-of-order=true"
					)) {
					// expected failure
				}
			})
				.hasStackTraceContaining("pilot-domain-code");
		}
	}
}
