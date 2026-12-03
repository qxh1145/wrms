package com.cfrms.api.core.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.cfrms.api.TestcontainersConfiguration;

import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class StrictJsonMapperTest {

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void serializesCamelCaseInstantLocalDateAndEnumName() throws Exception {
		SampleDto dto = new SampleDto("alphaValue", Instant.parse("2026-11-25T14:30:00Z"), LocalDate.of(2026, 11, 25),
			SampleStatus.IN_PROGRESS);

		String json = jsonMapper.writeValueAsString(dto);

		assertThat(json).contains("\"alphaValue\"");
		assertThat(json).contains("\"createdAt\"");
		assertThat(json).contains("\"2026-11-25T14:30:00Z\"");
		assertThat(json).contains("\"dueDate\":\"2026-11-25\"");
		assertThat(json).contains("\"status\":\"IN_PROGRESS\"");
		assertThat(json).doesNotContain("\"IN_PROGRESS\"".repeat(2));
	}

	@Test
	void deserializesInstantLocalDateAndEnumName() throws Exception {
		String json = """
			{"alphaValue":"beta","createdAt":"2026-11-25T14:30:00Z","dueDate":"2026-11-26","status":"SUBMITTED"}
			""";

		SampleDto dto = jsonMapper.readValue(json, SampleDto.class);

		assertThat(dto.alphaValue()).isEqualTo("beta");
		assertThat(dto.createdAt()).isEqualTo(Instant.parse("2026-11-25T14:30:00Z"));
		assertThat(dto.dueDate()).isEqualTo(LocalDate.of(2026, 11, 26));
		assertThat(dto.status()).isEqualTo(SampleStatus.SUBMITTED);
	}

	@Test
	void rejectsUnknownProperties() {
		String json = """
			{"alphaValue":"x","createdAt":"2026-11-25T14:30:00Z","dueDate":"2026-11-25","status":"SUBMITTED","extra":1}
			""";

		assertThatThrownBy(() -> jsonMapper.readValue(json, SampleDto.class))
			.isInstanceOf(UnrecognizedPropertyException.class);
	}

	@Test
	void rejectsNumericEnumOrdinal() {
		String json = """
			{"alphaValue":"x","createdAt":"2026-11-25T14:30:00Z","dueDate":"2026-11-25","status":0}
			""";

		assertThatThrownBy(() -> jsonMapper.readValue(json, SampleDto.class))
			.isInstanceOf(DatabindException.class)
			.satisfiesAnyOf(
				ex -> assertThat(ex).isInstanceOf(InvalidFormatException.class),
				ex -> assertThat(ex.toString()).containsIgnoringCase("enum"));
	}

	enum SampleStatus {
		SUBMITTED,
		IN_PROGRESS
	}

	record SampleDto(String alphaValue, Instant createdAt, LocalDate dueDate, SampleStatus status) {
	}
}
