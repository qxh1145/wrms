package com.cfrms.api.core.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.TestProbeSecurityConfiguration;
import com.cfrms.api.core.error.ErrorProbeControllers;
import com.cfrms.api.jobs.UnattachedImageCleanupUseCase;

import tools.jackson.databind.JsonNode;

/**
 * Compares runtime Jackson JSON property names with schemas in {@code contracts/openapi.json}
 * (Story 0.6 / R1 việc 5). Documents Jackson 2 vs 3 handling: springdoc 3.2.0 on Boot 4.1 uses
 * swagger-core with the Boot Jackson 3 stack for model property names in this setup; this test
 * fails if names drift.
 */
@ActiveProfiles("test")
@Import({
	TestcontainersConfiguration.class,
	TestProbeSecurityConfiguration.class,
	ErrorProbeControllers.class
})

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiFieldNameIT {

	private static JsonNode schemas;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

	@Autowired
	private UnattachedImageCleanupUseCase unattachedImageCleanupUseCase;

	@BeforeAll
	static void loadSchemas() throws Exception {
		assertThat(OpenApiContractIT.CONTRACT_PATH).exists();
		JsonNode root = OpenApiJsonSupport.parse(Files.readString(OpenApiContractIT.CONTRACT_PATH, StandardCharsets.UTF_8));
		schemas = root.path("components").path("schemas");
		assertThat(schemas.isObject()).isTrue();
	}

	@Test
	void healthResponseJsonKeysMatchOpenApiSchema() throws Exception {
		jdbcTemplate.update("DELETE FROM job_run");
		try {
			unattachedImageCleanupUseCase.cleanExpiredUploads();
			MvcResult result = mockMvc.perform(get("/api/v1/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.db").value("UP"))
				.andExpect(jsonPath("$.jobs[0].jobName").value("UNATTACHED_IMAGE_CLEANUP"))
				.andReturn();

			JsonNode body = OpenApiJsonSupport.parse(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
			assertJsonKeysMatchSchema(body, "HealthResponse");
			assertThat(body.path("jobs").isArray()).isTrue();
			assertThat(body.path("jobs")).isNotEmpty();
			for (JsonNode jobSummary : body.path("jobs")) {
				assertJsonKeysMatchSchema(jobSummary, "JobHealthSummary");
			}
		}
		finally {
			jdbcTemplate.update("DELETE FROM job_run");
		}
	}

	@Test
	void apiErrorWithNullFieldsMatchesOpenApiSchema() throws Exception {
		MvcResult result = mockMvc.perform(get("/api/v1/__test/business").with(user("tester")))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.fields").value(org.hamcrest.Matchers.nullValue()))
			.andReturn();

		JsonNode body = OpenApiJsonSupport.parse(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
		assertJsonKeysMatchSchema(body, "ApiError");
		assertThat(body.get("fields").isNull()).isTrue();
	}

	@Test
	void validationErrorFieldsArrayKeysMatchOpenApiSchema() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/__test/validate")
				.with(user("tester"))
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields[0].field").value("name"))
			.andExpect(jsonPath("$.fields[0].message").isString())
			.andReturn();

		JsonNode body = OpenApiJsonSupport.parse(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
		assertJsonKeysMatchSchema(body, "ApiError");
		assertThat(body.path("fields").isArray()).isTrue();
		assertThat(body.path("fields")).isNotEmpty();
		for (JsonNode fieldError : body.path("fields")) {
			assertJsonKeysMatchSchema(fieldError, "ApiErrorField");
		}
	}

	private static void assertJsonKeysMatchSchema(JsonNode body, String schemaName) {
		JsonNode schema = schemas.path(schemaName);
		assertThat(schema.isMissingNode()).as("schema %s", schemaName).isFalse();
		Set<String> schemaKeys = propertyNames(schema);
		Set<String> jsonKeys = objectKeys(body);
		assertThat(jsonKeys)
			.as("JSON keys for %s must equal OpenAPI schema property names", schemaName)
			.isEqualTo(schemaKeys);
	}

	private static Set<String> propertyNames(JsonNode schema) {
		JsonNode properties = schema.path("properties");
		assertThat(properties.isObject()).as("schema properties").isTrue();
		Set<String> names = new HashSet<>();
		for (Map.Entry<String, JsonNode> entry : properties.properties()) {
			names.add(entry.getKey());
		}
		return names;
	}

	private static Set<String> objectKeys(JsonNode body) {
		assertThat(body.isObject()).isTrue();
		Set<String> names = new HashSet<>();
		for (Map.Entry<String, JsonNode> entry : body.properties()) {
			names.add(entry.getKey());
		}
		return names;
	}
}
