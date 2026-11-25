package com.cfrms.api.core.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.cfrms.api.TestcontainersConfiguration;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LenientExternalJsonMapperTest {

	@Autowired
	private JsonMapper strictJsonMapper;

	@Autowired
	private LenientExternalJsonMapper lenientExternalJsonMapper;

	@Test
	void lenientMapperReadsSyntheticZaloFixtureWithExtraFields() throws Exception {
		String fixture = readFixture();

		SyntheticZaloMeResponse response = lenientExternalJsonMapper.mapper()
			.readValue(fixture, SyntheticZaloMeResponse.class);

		assertThat(response.id()).isEqualTo("zalo-user-1001");
		assertThat(response.name()).isEqualTo("Nguyen Van A");
		assertThat(response.picture().data().url()).isEqualTo("https://example.invalid/avatar.png");
	}

	@Test
	void strictMapperRejectsSameSyntheticZaloFixture() throws Exception {
		String fixture = readFixture();

		assertThatThrownBy(() -> strictJsonMapper.readValue(fixture, SyntheticZaloMeResponse.class))
			.isInstanceOf(UnrecognizedPropertyException.class);
	}

	@Test
	void lenientMapperDoesNotWeakenStrictMapper() throws Exception {
		assertThat(strictJsonMapper.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)).isTrue();
		assertThat(lenientExternalJsonMapper.mapper().isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES))
			.isFalse();

		String fixture = readFixture();
		lenientExternalJsonMapper.mapper().readValue(fixture, SyntheticZaloMeResponse.class);

		assertThat(strictJsonMapper.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)).isTrue();
		assertThatThrownBy(() -> strictJsonMapper.readValue(fixture, SyntheticZaloMeResponse.class))
			.isInstanceOf(UnrecognizedPropertyException.class);
	}

	private static String readFixture() throws Exception {
		try (InputStream in = LenientExternalJsonMapperTest.class
			.getResourceAsStream("/fixtures/zalo/synthetic-zalo-me-response.json")) {
			assertThat(in).isNotNull();
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	record SyntheticZaloMeResponse(String id, String name, Picture picture) {
	}

	record Picture(PictureData data) {
	}

	record PictureData(String url) {
	}
}
