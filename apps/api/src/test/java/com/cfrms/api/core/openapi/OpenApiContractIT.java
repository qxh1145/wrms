package com.cfrms.api.core.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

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

import tools.jackson.databind.JsonNode;

/**
 * Generates the handed-off OpenAPI document and compares it to {@code contracts/openapi.json}.
 * <p>
 * Regenerate the committed file (from {@code apps/api}):
 * {@code .\mvnw.cmd -Dcfrms.openapi.write=true -Dtest=OpenApiContractIT#openApiContractMatchesCommittedFile test}
 */
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractIT {

	static final Path CONTRACT_PATH = Path.of("..", "..", "contracts", "openapi.json").normalize().toAbsolutePath();

	@Autowired
	private MockMvc mockMvc;

	@Test
	void openApiContractMatchesCommittedFile() throws Exception {
		MvcResult result = mockMvc.perform(get("/v3/api-docs/cfrms-v1").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andReturn();

		String generated = OpenApiJsonSupport.canonicalize(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
		assertOpenApiInvariants(OpenApiJsonSupport.parse(generated));

		if (Boolean.parseBoolean(System.getProperty("cfrms.openapi.write", "false"))) {
			Files.createDirectories(CONTRACT_PATH.getParent());
			Files.writeString(CONTRACT_PATH, generated, StandardCharsets.UTF_8);
		}

		assertThat(CONTRACT_PATH).as("committed OpenAPI contract").exists();
		String committed = OpenApiJsonSupport.canonicalize(Files.readString(CONTRACT_PATH, StandardCharsets.UTF_8));
		assertThat(generated)
			.as("Generated OpenAPI must match contracts/openapi.json. Re-run with -Dcfrms.openapi.write=true to refresh.")
			.isEqualTo(committed);
	}

	private static void assertOpenApiInvariants(JsonNode root) {
		assertThat(root.path("openapi").asString()).isEqualTo("3.0.3");
		JsonNode schemas = root.path("components").path("schemas");
		assertThat(schemas.path("HealthStatus").path("enum").isArray()).isTrue();
		assertThat(schemas.path("JobRunStatus").path("enum").isArray()).isTrue();
		assertThat(schemas.path("ApiErrorCode").path("enum").isArray()).isTrue();
		assertThat(schemas.path("HealthResponse").path("required").toString())
			.contains("status").contains("db").contains("ai").contains("jobs");
		assertThat(schemas.path("JobHealthSummary").path("required").toString())
			.contains("jobName").contains("status").contains("startedAt").contains("finishedAt");
		assertThat(schemas.path("JobHealthSummary").path("properties").has("processedCount")).isFalse();
		assertThat(schemas.path("ApiError").path("required").toString()).contains("code").contains("message");
		JsonNode fields = schemas.path("ApiError").path("properties").path("fields");
		assertThat(fields.path("type").asString()).isEqualTo("array");
		assertThat(fields.path("nullable").asBoolean()).isTrue();
		assertThat(schemas.path("ApiError").path("properties").path("message").path("type").asString())
			.isEqualTo("string");
		assertThat(schemas.path("ApiErrorField").path("properties").path("field").path("type").asString())
			.isEqualTo("string");

		JsonNode healthGet = root.path("paths").path("/api/v1/health").path("get");
		assertThat(healthGet.isMissingNode()).isFalse();
		assertThat(healthGet.path("responses").path("200").isMissingNode()).isFalse();
		assertThat(healthGet.path("responses").path("503").isMissingNode()).isFalse();
		JsonNode error400 = healthGet.path("responses").path("400");
		assertThat(error400.isMissingNode()).isFalse();
		String ref400 = error400.path("content").path("application/json").path("schema").path("$ref").asString();
		assertThat(ref400).contains("ApiError");

		boolean hasTestPath = root.path("paths").properties().stream()
			.anyMatch(e -> e.getKey().contains("__test"));
		assertThat(hasTestPath).as("test-only routes must not appear in the handed-off contract").isFalse();
	}
}
