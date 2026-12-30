package com.cfrms.api.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthProbeSupport;
import com.cfrms.api.core.auth.AuthProperties;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.CreatedSession;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.auth.SessionAuthenticationFilter;
import com.cfrms.api.core.settings.MobileAppVersionFilter;

import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, AuthProbeSupport.class })
@SpringBootTest
@AutoConfigureMockMvc
class AdminCatalogManagementIT {

	private static final String ADMIN_PASSWORD = "test-only-admin-catalog-fixture";
	private static final String PILOT_DOMAIN = "RAC_VE_SINH";
	private static final String NON_PILOT_DOMAIN = "TIENG_ON";
	private static final String CONFIG_EVENTS_SQL = """
		SELECT COUNT(*) FROM history_event
		WHERE scope = 'CONFIG' AND event_type IN ('DOMAIN_CONFIG_CHANGED', 'CATEGORY_CONFIG_CHANGED')
		""";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private AuthProbeSupport authProbeSupport;

	@Autowired
	private AuthProperties authProperties;

	@Autowired
	private JsonMapper jsonMapper;

	private UUID adminId;
	private Cookie adminCookie;
	private CreatedSession residentSession;
	private List<Map<String, Object>> seedDomains;
	private List<Map<String, Object>> seedCategories;

	@BeforeEach
	void setUp() {
		authProbeSupport.cleanAuthTables();
		seedDomains = jdbcTemplate.queryForList("SELECT id, name, hidden_at FROM domain");
		seedCategories = jdbcTemplate.queryForList("SELECT id, name, hidden_at FROM category");
		adminId = authProbeSupport.insertStaffUser(
			Role.ADMIN,
			"admin.catalog." + UUID.randomUUID(),
			"Quản trị viên",
			ADMIN_PASSWORD,
			false
		);
		adminCookie = new Cookie(
			authProperties.cookieName(),
			authProbeSupport.createSession(adminId, Role.ADMIN).rawToken()
		);
		UUID residentId = authProbeSupport.insertUser(Role.RESIDENT);
		residentSession = authProbeSupport.createSession(residentId, Role.RESIDENT);
	}

	@AfterEach
	void restoreSeedCatalog() {
		List<UUID> seedDomainIds = seedDomains.stream().map(row -> (UUID) row.get("id")).toList();
		List<UUID> seedCategoryIds = seedCategories.stream().map(row -> (UUID) row.get("id")).toList();
		for (UUID id : jdbcTemplate.queryForList("SELECT id FROM category", UUID.class)) {
			if (!seedCategoryIds.contains(id)) {
				jdbcTemplate.update("DELETE FROM category WHERE id = ?", id);
			}
		}
		for (UUID id : jdbcTemplate.queryForList("SELECT id FROM domain", UUID.class)) {
			if (!seedDomainIds.contains(id)) {
				jdbcTemplate.update("DELETE FROM domain WHERE id = ?", id);
			}
		}
		for (Map<String, Object> row : seedDomains) {
			jdbcTemplate.update("UPDATE domain SET name = ?, hidden_at = ? WHERE id = ?",
				row.get("name"), row.get("hidden_at"), row.get("id"));
		}
		for (Map<String, Object> row : seedCategories) {
			jdbcTemplate.update("UPDATE category SET name = ?, hidden_at = ? WHERE id = ?",
				row.get("name"), row.get("hidden_at"), row.get("id"));
		}
	}

	@Test
	void listsAllDomainsWithCategoriesIncludingHiddenRowsAndPilotFlag() throws Exception {
		jdbcTemplate.update("UPDATE domain SET hidden_at = now() WHERE code = ?", NON_PILOT_DOMAIN);
		jdbcTemplate.update("UPDATE category SET hidden_at = now() WHERE code = 'XAC_DONG_VAT'");

		JsonNode body = listDomains();
		assertThat(body.path("items").size()).isEqualTo(5);
		int categoryCount = 0;
		for (JsonNode domain : body.path("items")) {
			categoryCount += domain.path("categories").size();
			assertThat(domain.path("pilot").asBoolean()).isEqualTo(PILOT_DOMAIN.equals(domain.path("code").asString()));
			UUID domainId = UUID.fromString(domain.path("id").asString());
			for (JsonNode category : domain.path("categories")) {
				assertThat(jdbcTemplate.queryForObject(
					"SELECT domain_id FROM category WHERE id = ?",
					UUID.class,
					UUID.fromString(category.path("id").asString())
				)).isEqualTo(domainId);
			}
		}
		assertThat(categoryCount).isEqualTo(16);

		JsonNode hiddenDomain = domainByCode(body, NON_PILOT_DOMAIN);
		assertThat(hiddenDomain.path("hiddenAt").isTextual()).isTrue();
		assertThat(hiddenDomain.path("categories").size()).isEqualTo(3);
		assertThat(hiddenDomain.path("categories").get(0).path("hiddenAt").isNull()).isTrue();

		JsonNode pilot = domainByCode(body, PILOT_DOMAIN);
		assertThat(pilot.path("hiddenAt").isNull()).isTrue();
		assertThat(categoryByCode(pilot, "XAC_DONG_VAT").path("hiddenAt").isTextual()).isTrue();
		assertThat(categoryByCode(pilot, "RAC_TON_DONG").path("hiddenAt").isNull()).isTrue();
	}

	@Test
	void createsDomainAndCategoryUnderIt() throws Exception {
		String code = newDomainCode();
		MvcResult domainResult = mockMvc.perform(adminPost("/api/v1/admin/domains",
				json(Map.of("code", "  " + code + "  ", "name", "  Lĩnh vực kiểm thử  "))))
			.andExpect(status().isCreated())
			.andExpect(header().exists(HttpHeaders.LOCATION))
			.andReturn();
		UUID domainId = idFromLocation(domainResult, "/api/v1/admin/domains/");
		assertThat(jdbcTemplate.queryForMap("SELECT code, name, hidden_at FROM domain WHERE id = ?", domainId))
			.containsEntry("code", code)
			.containsEntry("name", "Lĩnh vực kiểm thử")
			.containsEntry("hidden_at", null);

		MvcResult categoryResult = mockMvc.perform(adminPost("/api/v1/admin/categories",
				json(Map.of("domainId", domainId.toString(), "name", "  Loại kiểm thử  "))))
			.andExpect(status().isCreated())
			.andExpect(header().exists(HttpHeaders.LOCATION))
			.andReturn();
		UUID categoryId = idFromLocation(categoryResult, "/api/v1/admin/categories/");
		assertThat(jdbcTemplate.queryForMap("SELECT domain_id, name FROM category WHERE id = ?", categoryId))
			.containsEntry("domain_id", domainId)
			.containsEntry("name", "Loại kiểm thử");

		JsonNode created = domainByCode(listDomains(), code);
		assertThat(created.path("pilot").asBoolean()).isFalse();
		assertThat(created.path("categories").size()).isEqualTo(1);
		assertThat(created.path("categories").get(0).path("id").asString()).isEqualTo(categoryId.toString());
		assertThat(residentDomainCodes()).contains(code);
	}

	@Test
	void rejectsDuplicateDomainCodeWithAlreadyExists() throws Exception {
		String code = newDomainCode();
		createDomain(code, "Lĩnh vực gốc");
		long eventsBefore = configEventCount();
		int domainsBefore = domainCount();

		for (String duplicate : List.of(code, NON_PILOT_DOMAIN)) {
			mockMvc.perform(adminPost("/api/v1/admin/domains", json(Map.of("code", duplicate, "name", "Trùng mã"))))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("ALREADY_EXISTS"))
				.andExpect(jsonPath("$.fields[0].field").value("code"));
		}

		assertThat(domainCount()).isEqualTo(domainsBefore);
		assertThat(configEventCount()).isEqualTo(eventsBefore);
	}

	@Test
	void generatesCategoryCodeFromIdAndRejectsCodeField() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID first = createCategory(domainId, "Cùng tên");
		UUID second = createCategory(domainId, "Cùng tên");

		String firstCode = categoryCode(first);
		String secondCode = categoryCode(second);
		assertThat(firstCode).isNotEqualTo(secondCode);
		assertThat(firstCode).isEqualTo(expectedCategoryCode(first));
		assertThat(secondCode).isEqualTo(expectedCategoryCode(second));

		int categoriesBefore = categoryCount();
		Map<String, Object> withCode = new LinkedHashMap<>();
		withCode.put("domainId", domainId.toString());
		withCode.put("name", "Có mã");
		withCode.put("code", "CUSTOM_CODE");
		mockMvc.perform(adminPost("/api/v1/admin/categories", json(withCode)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
		assertThat(categoryCount()).isEqualTo(categoriesBefore);

		mockMvc.perform(adminPatch("/api/v1/admin/categories/" + first,
				json(Map.of("name", "Tên mới", "code", "CUSTOM_CODE"))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
		assertThat(categoryCode(first)).isEqualTo(firstCode);
		assertThat(categoryName(first)).isEqualTo("Cùng tên");
	}

	@Test
	void contractHasNoCodeOnCategoryRequests() throws Exception {
		JsonNode schemas = jsonMapper.readTree(mockMvc.perform(get("/v3/api-docs/cfrms-v1").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString())
			.path("components")
			.path("schemas");
		JsonNode create = schemas.path("AdminCreateCategoryRequest").path("properties");
		JsonNode update = schemas.path("AdminUpdateCategoryRequest").path("properties");
		assertThat(create.has("name")).isTrue();
		assertThat(create.has("domainId")).isTrue();
		assertThat(create.has("code")).isFalse();
		assertThat(update.has("name")).isTrue();
		assertThat(update.has("code")).isFalse();
	}

	@Test
	void validatesRequiredFieldsWithFieldErrors() throws Exception {
		long eventsBefore = configEventCount();

		Map<String, Object> blankDomain = new LinkedHashMap<>();
		blankDomain.put("code", " ");
		blankDomain.put("name", "");
		assertThat(fieldNames(validationError(adminPost("/api/v1/admin/domains", json(blankDomain)))))
			.containsExactlyInAnyOrder("code", "name");

		assertThat(fieldNames(validationError(adminPost("/api/v1/admin/categories", json(Map.of("name", ""))))))
			.containsExactlyInAnyOrder("domainId", "name");

		assertThat(fieldNames(validationError(adminPost("/api/v1/admin/categories",
				json(Map.of("domainId", UUID.randomUUID().toString(), "name", "Không có Lĩnh vực"))))))
			.containsExactly("domainId");

		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryId("XAC_DONG_VAT");
		assertThat(fieldNames(validationError(adminPatch("/api/v1/admin/domains/" + domainId, "{}"))))
			.containsExactly("name");
		assertThat(fieldNames(validationError(adminPatch("/api/v1/admin/domains/" + domainId, json(Map.of("name", " "))))))
			.containsExactly("name");
		assertThat(fieldNames(validationError(adminPatch("/api/v1/admin/categories/" + categoryId, "{}"))))
			.containsExactly("name");

		assertThat(configEventCount()).isEqualTo(eventsBefore);
	}

	@Test
	void renamesDomainAndCategory() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryIdsOf(domainId).get(0);
		String categoryCodeBefore = categoryCode(categoryId);

		mockMvc.perform(adminPatch("/api/v1/admin/domains/" + domainId, json(Map.of("name", "  Tiếng ồn đô thị  "))))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPatch("/api/v1/admin/categories/" + categoryId, json(Map.of("name", "Loại đổi tên"))))
			.andExpect(status().isNoContent());

		assertThat(jdbcTemplate.queryForMap("SELECT code, name FROM domain WHERE id = ?", domainId))
			.containsEntry("code", NON_PILOT_DOMAIN)
			.containsEntry("name", "Tiếng ồn đô thị");
		assertThat(jdbcTemplate.queryForMap("SELECT code, name, domain_id FROM category WHERE id = ?", categoryId))
			.containsEntry("code", categoryCodeBefore)
			.containsEntry("name", "Loại đổi tên")
			.containsEntry("domain_id", domainId);
	}

	@Test
	void rejectsDomainCodeChangeAndCategoryMove() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryIdsOf(domainId).get(0);
		UUID otherDomainId = domainId(PILOT_DOMAIN);
		String domainName = domainName(domainId);
		String categoryName = categoryName(categoryId);
		long eventsBefore = configEventCount();

		for (String code : List.of("DOI_MA", NON_PILOT_DOMAIN)) {
			assertThat(fieldNames(validationError(adminPatch("/api/v1/admin/domains/" + domainId,
					json(Map.of("code", code, "name", "Tên khác"))))))
				.containsExactly("code");
		}
		for (UUID target : List.of(otherDomainId, domainId)) {
			assertThat(fieldNames(validationError(adminPatch("/api/v1/admin/categories/" + categoryId,
					json(Map.of("domainId", target.toString(), "name", "Tên khác"))))))
				.containsExactly("domainId");
		}

		assertThat(jdbcTemplate.queryForMap("SELECT code, name FROM domain WHERE id = ?", domainId))
			.containsEntry("code", NON_PILOT_DOMAIN)
			.containsEntry("name", domainName);
		assertThat(jdbcTemplate.queryForMap("SELECT domain_id, name FROM category WHERE id = ?", categoryId))
			.containsEntry("domain_id", domainId)
			.containsEntry("name", categoryName);
		assertThat(configEventCount()).isEqualTo(eventsBefore);
	}

	@Test
	void hiddenCategoryLeavesResidentCatalogButRowRemains() throws Exception {
		UUID categoryId = categoryId("XAC_DONG_VAT");
		String name = categoryName(categoryId);
		assertThat(residentCategoryCodes()).contains("XAC_DONG_VAT");

		mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/hide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(residentCategoryCodes()).doesNotContain("XAC_DONG_VAT");
		Map<String, Object> row = jdbcTemplate.queryForMap("SELECT name, hidden_at FROM category WHERE id = ?", categoryId);
		assertThat(row.get("name")).isEqualTo(name);
		assertThat(row.get("hidden_at")).isNotNull();
		JsonNode listed = categoryByCode(domainByCode(listDomains(), PILOT_DOMAIN), "XAC_DONG_VAT");
		assertThat(listed.path("name").asString()).isEqualTo(name);
		assertThat(listed.path("hiddenAt").isTextual()).isTrue();
	}

	@Test
	void hiddenDomainRemovesItAndItsCategoriesFromResidentCatalog() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		List<String> categoryCodes = categoryCodesOf(domainId);
		assertThat(categoryCodes).hasSize(3);
		assertThat(residentCategoryCodes()).containsAll(categoryCodes);

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(residentDomainCodes()).doesNotContain(NON_PILOT_DOMAIN);
		assertThat(residentCategoryCodes()).doesNotContainAnyElementsOf(categoryCodes);
		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM category WHERE domain_id = ? AND hidden_at IS NOT NULL",
			Integer.class,
			domainId
		)).isZero();
	}

	@Test
	void unhidingDomainKeepsIndividuallyHiddenCategoryHidden() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		List<UUID> categoryIds = categoryIdsOf(domainId);
		UUID hiddenCategory = categoryIds.get(0);
		UUID visibleCategory = categoryIds.get(1);
		String hiddenCode = categoryCode(hiddenCategory);
		String visibleCode = categoryCode(visibleCategory);

		mockMvc.perform(adminPost("/api/v1/admin/categories/" + hiddenCategory + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(domainName(domainId)).isNotBlank();
		assertThat(categoryName(hiddenCategory)).isNotBlank();
		assertThat(categoryName(visibleCategory)).isNotBlank();
		assertThat(residentCategoryCodes()).doesNotContain(hiddenCode, visibleCode);

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/unhide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(residentDomainCodes()).contains(NON_PILOT_DOMAIN);
		assertThat(residentCategoryCodes()).contains(visibleCode).doesNotContain(hiddenCode);
		assertThat(categoryHiddenAt(hiddenCategory)).isNotNull();
		assertThat(categoryHiddenAt(visibleCategory)).isNull();
	}

	@Test
	void categoryCommandsUseOwnHiddenStateUnderHiddenDomain() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		List<UUID> categoryIds = categoryIdsOf(domainId);
		UUID first = categoryIds.get(0);
		UUID second = categoryIds.get(1);
		String firstCode = categoryCode(first);
		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());

		mockMvc.perform(adminPost("/api/v1/admin/categories/" + second + "/unhide", "{}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + first + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + first + "/hide", "{}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("INVALID_STATE"));
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + first + "/unhide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(categoryHiddenAt(first)).isNull();
		assertThat(residentCategoryCodes()).doesNotContain(firstCode);

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/unhide", "{}"))
			.andExpect(status().isNoContent());
		assertThat(residentCategoryCodes()).contains(firstCode);
	}

	@Test
	void pilotDomainCannotBeHiddenButCanBeRenamed() throws Exception {
		UUID pilotId = domainId(PILOT_DOMAIN);
		long hiddenEventsBefore = domainEventCount(pilotId, "HIDDEN");

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + pilotId + "/hide", "{}"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("PILOT_DOMAIN_PROTECTED"));
		assertThat(jdbcTemplate.queryForObject("SELECT hidden_at FROM domain WHERE id = ?", Timestamp.class, pilotId))
			.isNull();
		assertThat(domainEventCount(pilotId, "HIDDEN")).isEqualTo(hiddenEventsBefore);

		mockMvc.perform(adminPatch("/api/v1/admin/domains/" + pilotId, json(Map.of("name", "Rác thải đô thị"))))
			.andExpect(status().isNoContent());
		assertThat(domainName(pilotId)).isEqualTo("Rác thải đô thị");
		assertThat(domainByCode(listDomains(), PILOT_DOMAIN).path("pilot").asBoolean()).isTrue();
	}

	@Test
	void unhideRestoresResidentVisibility() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryId("XAC_DONG_VAT");

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		assertThat(residentDomainCodes()).doesNotContain(NON_PILOT_DOMAIN);
		assertThat(residentCategoryCodes()).doesNotContain("XAC_DONG_VAT");

		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/unhide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/unhide", "{}"))
			.andExpect(status().isNoContent());
		assertThat(residentDomainCodes()).contains(NON_PILOT_DOMAIN);
		assertThat(residentCategoryCodes()).contains("XAC_DONG_VAT").containsAll(categoryCodesOf(domainId));
	}

	@Test
	void rejectsInvalidHideUnhideTransitions() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryId("XAC_DONG_VAT");
		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		long eventsBefore = configEventCount();

		for (String path : List.of(
			"/api/v1/admin/domains/" + domainId + "/hide",
			"/api/v1/admin/categories/" + categoryId + "/hide",
			"/api/v1/admin/domains/" + domainId(PILOT_DOMAIN) + "/unhide",
			"/api/v1/admin/categories/" + categoryId("RAC_TON_DONG") + "/unhide"
		)) {
			mockMvc.perform(adminPost(path, "{}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("INVALID_STATE"));
		}
		assertThat(configEventCount()).isEqualTo(eventsBefore);
	}

	@Test
	void recordsOneConfigEventPerSuccessfulCommand() throws Exception {
		UUID domainId = createDomain(newDomainCode(), "Lĩnh vực có lịch sử");
		UUID categoryId = createCategory(domainId, "Loại có lịch sử");

		mockMvc.perform(adminPatch("/api/v1/admin/domains/" + domainId, json(Map.of("name", "Đã sửa"))))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPatch("/api/v1/admin/categories/" + categoryId, json(Map.of("name", "Đã sửa"))))
			.andExpect(status().isNoContent());
		for (String action : List.of("hide", "unhide")) {
			mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/" + action, "{}"))
				.andExpect(status().isNoContent());
			mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/" + action, "{}"))
				.andExpect(status().isNoContent());
		}

		List<Map<String, Object>> domainEvents = jdbcTemplate.queryForList(
			"""
			SELECT actor_type, actor_user_id, payload ->> 'action' AS action, occurred_at
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'DOMAIN_CONFIG_CHANGED' AND payload ->> 'domainId' = ?
			""",
			domainId.toString()
		);
		List<Map<String, Object>> categoryEvents = jdbcTemplate.queryForList(
			"""
			SELECT actor_type, actor_user_id, payload ->> 'action' AS action, payload ->> 'domainId' AS domain_id,
			       occurred_at
			FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'CATEGORY_CONFIG_CHANGED' AND payload ->> 'categoryId' = ?
			""",
			categoryId.toString()
		);

		for (List<Map<String, Object>> events : List.of(domainEvents, categoryEvents)) {
			assertThat(events).extracting(row -> row.get("action"))
				.containsExactlyInAnyOrder("CREATED", "UPDATED", "HIDDEN", "UNHIDDEN");
			assertThat(events).allSatisfy(event -> {
				assertThat(event.get("actor_type")).isEqualTo("USER");
				assertThat(event.get("actor_user_id").toString()).isEqualTo(adminId.toString());
				assertThat(event.get("occurred_at")).isNotNull();
			});
		}
		assertThat(categoryEvents).allSatisfy(event ->
			assertThat(event.get("domain_id")).isEqualTo(domainId.toString()));
	}

	@Test
	void noDeleteRoutesAndHideSetsTimestamp() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryIdsOf(domainId).get(0);
		for (String path : List.of("/api/v1/admin/domains/" + domainId, "/api/v1/admin/categories/" + categoryId)) {
			mockMvc.perform(delete(path)
					.cookie(adminCookie)
					.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue()))
				.andExpect(status().isMethodNotAllowed());
		}

		int domainsBefore = domainCount();
		int categoriesBefore = categoryCount();
		mockMvc.perform(adminPost("/api/v1/admin/categories/" + categoryId + "/hide", "{}"))
			.andExpect(status().isNoContent());
		mockMvc.perform(adminPost("/api/v1/admin/domains/" + domainId + "/hide", "{}"))
			.andExpect(status().isNoContent());

		assertThat(domainCount()).isEqualTo(domainsBefore);
		assertThat(categoryCount()).isEqualTo(categoriesBefore);
		assertThat(jdbcTemplate.queryForObject("SELECT hidden_at FROM domain WHERE id = ?", Timestamp.class, domainId))
			.isNotNull();
		assertThat(categoryHiddenAt(categoryId)).isNotNull();
	}

	@Test
	void unknownIdsReturn404() throws Exception {
		UUID unknown = UUID.randomUUID();
		for (String kind : List.of("domains", "categories")) {
			String base = "/api/v1/admin/" + kind + "/" + unknown;
			mockMvc.perform(adminPatch(base, json(Map.of("name", "Không tồn tại"))))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
			for (String action : List.of("/hide", "/unhide")) {
				mockMvc.perform(adminPost(base + action, "{}"))
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.code").value("NOT_FOUND"));
			}
		}
	}

	@Test
	void nonAdminRolesAreForbiddenOnEveryCatalogRoute() throws Exception {
		UUID domainId = domainId(NON_PILOT_DOMAIN);
		UUID categoryId = categoryIdsOf(domainId).get(0);
		String domainName = domainName(domainId);
		String categoryName = categoryName(categoryId);
		int domainsBefore = domainCount();
		int categoriesBefore = categoryCount();
		long eventsBefore = configEventCount();

		for (Role role : List.of(Role.RESIDENT, Role.TASK_ASSIGNEE, Role.WARD_OFFICER, Role.WARD_LEADER)) {
			UUID userId = authProbeSupport.insertUser(role);
			CreatedSession session = authProbeSupport.createSession(userId, role);
			for (MockHttpServletRequestBuilder request : List.of(
				get("/api/v1/admin/domains"),
				post("/api/v1/admin/domains").contentType(MediaType.APPLICATION_JSON)
					.content(json(Map.of("code", newDomainCode(), "name", "Không được tạo"))),
				patch("/api/v1/admin/domains/" + domainId).contentType(MediaType.APPLICATION_JSON)
					.content(json(Map.of("name", "Không được sửa"))),
				post("/api/v1/admin/domains/" + domainId + "/hide"),
				post("/api/v1/admin/domains/" + domainId + "/unhide"),
				post("/api/v1/admin/categories").contentType(MediaType.APPLICATION_JSON)
					.content(json(Map.of("domainId", domainId.toString(), "name", "Không được tạo"))),
				patch("/api/v1/admin/categories/" + categoryId).contentType(MediaType.APPLICATION_JSON)
					.content(json(Map.of("name", "Không được sửa"))),
				post("/api/v1/admin/categories/" + categoryId + "/hide"),
				post("/api/v1/admin/categories/" + categoryId + "/unhide")
			)) {
				mockMvc.perform(withSession(request, role, session))
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.code").value("FORBIDDEN"));
			}
		}

		assertThat(domainCount()).isEqualTo(domainsBefore);
		assertThat(categoryCount()).isEqualTo(categoriesBefore);
		assertThat(domainName(domainId)).isEqualTo(domainName);
		assertThat(categoryName(categoryId)).isEqualTo(categoryName);
		assertThat(categoryHiddenAt(categoryId)).isNull();
		assertThat(configEventCount()).isEqualTo(eventsBefore);
	}

	@Test
	void unauthenticatedCallsReturn401() throws Exception {
		mockMvc.perform(get("/api/v1/admin/domains"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		mockMvc.perform(post("/api/v1/admin/domains/" + domainId(NON_PILOT_DOMAIN) + "/hide")
				.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue()))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		assertThat(jdbcTemplate.queryForObject(
			"SELECT hidden_at FROM domain WHERE code = ?", Timestamp.class, NON_PILOT_DOMAIN)).isNull();
	}

	private UUID createDomain(String code, String name) throws Exception {
		MvcResult result = mockMvc.perform(adminPost("/api/v1/admin/domains", json(Map.of("code", code, "name", name))))
			.andExpect(status().isCreated())
			.andReturn();
		return idFromLocation(result, "/api/v1/admin/domains/");
	}

	private UUID createCategory(UUID domainId, String name) throws Exception {
		MvcResult result = mockMvc.perform(adminPost("/api/v1/admin/categories",
				json(Map.of("domainId", domainId.toString(), "name", name))))
			.andExpect(status().isCreated())
			.andReturn();
		return idFromLocation(result, "/api/v1/admin/categories/");
	}

	private static UUID idFromLocation(MvcResult result, String prefix) {
		String location = result.getResponse().getHeader(HttpHeaders.LOCATION);
		assertThat(location).startsWith(prefix);
		return UUID.fromString(location.substring(prefix.length()));
	}

	private static String expectedCategoryCode(UUID id) {
		return "CAT_" + id.toString().replace("-", "").toUpperCase(Locale.ROOT);
	}

	private JsonNode listDomains() throws Exception {
		return jsonMapper.readTree(mockMvc.perform(get("/api/v1/admin/domains").cookie(adminCookie))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString());
	}

	private JsonNode residentCatalog() throws Exception {
		return jsonMapper.readTree(mockMvc.perform(withSession(get("/api/v1/resident/categories"), Role.RESIDENT, residentSession))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString());
	}

	private Set<String> residentDomainCodes() throws Exception {
		Set<String> codes = new HashSet<>();
		for (JsonNode domain : residentCatalog().path("domains")) {
			codes.add(domain.path("code").asString());
		}
		return codes;
	}

	private Set<String> residentCategoryCodes() throws Exception {
		Set<String> codes = new HashSet<>();
		for (JsonNode domain : residentCatalog().path("domains")) {
			for (JsonNode category : domain.path("categories")) {
				codes.add(category.path("code").asString());
			}
		}
		return codes;
	}

	private static JsonNode domainByCode(JsonNode response, String code) {
		for (JsonNode item : response.path("items")) {
			if (code.equals(item.path("code").asString())) {
				return item;
			}
		}
		throw new AssertionError("Domain code not found: " + code);
	}

	private static JsonNode categoryByCode(JsonNode domain, String code) {
		for (JsonNode item : domain.path("categories")) {
			if (code.equals(item.path("code").asString())) {
				return item;
			}
		}
		throw new AssertionError("Category code not found: " + code);
	}

	private JsonNode validationError(MockHttpServletRequestBuilder request) throws Exception {
		return jsonMapper.readTree(mockMvc.perform(request)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andReturn()
			.getResponse()
			.getContentAsString());
	}

	private static List<String> fieldNames(JsonNode error) {
		List<String> names = new ArrayList<>();
		for (JsonNode field : error.path("fields")) {
			names.add(field.path("field").asString());
		}
		return names;
	}

	private UUID domainId(String code) {
		return jdbcTemplate.queryForObject("SELECT id FROM domain WHERE code = ?", UUID.class, code);
	}

	private UUID categoryId(String code) {
		return jdbcTemplate.queryForObject("SELECT id FROM category WHERE code = ?", UUID.class, code);
	}

	private List<UUID> categoryIdsOf(UUID domainId) {
		return jdbcTemplate.queryForList(
			"SELECT id FROM category WHERE domain_id = ? ORDER BY code", UUID.class, domainId);
	}

	private List<String> categoryCodesOf(UUID domainId) {
		return jdbcTemplate.queryForList(
			"SELECT code FROM category WHERE domain_id = ? ORDER BY code", String.class, domainId);
	}

	private String domainName(UUID id) {
		return jdbcTemplate.queryForObject("SELECT name FROM domain WHERE id = ?", String.class, id);
	}

	private String categoryName(UUID id) {
		return jdbcTemplate.queryForObject("SELECT name FROM category WHERE id = ?", String.class, id);
	}

	private String categoryCode(UUID id) {
		return jdbcTemplate.queryForObject("SELECT code FROM category WHERE id = ?", String.class, id);
	}

	private Timestamp categoryHiddenAt(UUID id) {
		return jdbcTemplate.queryForObject("SELECT hidden_at FROM category WHERE id = ?", Timestamp.class, id);
	}

	private int domainCount() {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM domain", Integer.class);
	}

	private int categoryCount() {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM category", Integer.class);
	}

	private long configEventCount() {
		return jdbcTemplate.queryForObject(CONFIG_EVENTS_SQL, Long.class);
	}

	private long domainEventCount(UUID domainId, String action) {
		return jdbcTemplate.queryForObject(
			"""
			SELECT COUNT(*) FROM history_event
			WHERE scope = 'CONFIG' AND event_type = 'DOMAIN_CONFIG_CHANGED'
			  AND payload ->> 'domainId' = ? AND payload ->> 'action' = ?
			""",
			Long.class,
			domainId.toString(),
			action
		);
	}

	private String newDomainCode() {
		return "IT_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
	}

	private String json(Map<String, ?> body) throws Exception {
		return jsonMapper.writeValueAsString(body);
	}

	private MockHttpServletRequestBuilder adminPost(String path, String body) {
		return post(path)
			.cookie(adminCookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private MockHttpServletRequestBuilder adminPatch(String path, String body) {
		return patch(path)
			.cookie(adminCookie)
			.header(SessionAuthenticationFilter.CLIENT_HEADER, ClientType.WEB.wireValue())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private MockHttpServletRequestBuilder withSession(
		MockHttpServletRequestBuilder builder,
		Role role,
		CreatedSession session
	) {
		ClientType client = role.expectedClientType();
		builder.header(SessionAuthenticationFilter.CLIENT_HEADER, client.wireValue());
		if (client == ClientType.WEB) {
			return builder.cookie(new Cookie(authProperties.cookieName(), session.rawToken()));
		}
		if (client == ClientType.MOBILE) {
			builder.header(MobileAppVersionFilter.APP_VERSION_HEADER, "0.1.0");
		}
		return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + session.rawToken());
	}
}
