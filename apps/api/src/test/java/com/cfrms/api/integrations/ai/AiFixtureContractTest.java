package com.cfrms.api.integrations.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;


import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

class AiFixtureContractTest {

	@Test
	void fixtureContractIsNotStrictWhenUnknownFieldsAreDisabledButContractBuildRemainsStrict() throws Exception {
		JsonMapper fixtureMapper = JsonMapper.builder()
			.enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

		AiAnalyzeRequest request = fixtureMapper.readValue(readFixture("analyze-request.json"), AiAnalyzeRequest.class);
		AiAnalyzeResponse response = fixtureMapper.readValue(readFixture("analyze-response.json"), AiAnalyzeResponse.class);

		assertThat(request.reportId()).isEqualTo("10000000-0000-4000-8000-000000000001");
		assertThat(response.report().targetGroups()).hasSize(1);
		assertThat(response.report().targetGroups().getFirst().score()).isEqualTo(0.875);
		assertThat(response.images().getFirst().fingerprint().version()).isEqualTo("mock-1");
		assertThat(fixtureMapper.writeValueAsString(response)).contains("\"modelVersion\"");
	}

	@Test
	void strictMapperRejectsUnknownFixtureFields() throws Exception {
		JsonMapper strictMapper = JsonMapper.builder()
			.enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

		assertThatThrownBy(() -> strictMapper.readValue(readFixture("analyze-request-extra-field.json"),
			AiAnalyzeRequest.class))
			.isInstanceOf(UnrecognizedPropertyException.class);
		assertThatThrownBy(() -> strictMapper.readValue(readFixture("analyze-response-extra-field.json"),
			AiAnalyzeResponse.class))
			.isInstanceOf(UnrecognizedPropertyException.class);
	}

	private String readFixture(String name) throws Exception {
		Path fixture = Path.of("..", "..", "contracts", "ai-fixtures", name).normalize();
		return Files.readString(fixture);
	}
}
