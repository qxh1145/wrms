package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class CorsPropertiesTest {

	@Test
	void defaultsToZaloMiniAppOriginWithoutCredentials() {
		CorsProperties props = new CorsProperties(null, null, false);

		assertThat(props.allowedOrigins()).containsExactly("https://h5.zdn.vn");
		assertThat(props.allowedHeaders()).containsExactly(
			"Authorization",
			"Content-Type",
			"X-Client",
			"X-App-Version",
			"Idempotency-Key"
		);
		assertThat(props.allowCredentials()).isFalse();
	}

	@Test
	void fallsBackToDefaultsWhenOriginsOrHeadersContainOnlyBlankStrings() {
		CorsProperties blankProps = new CorsProperties(List.of("", "   "), List.of("", "\t"), false);
		assertThat(blankProps.allowedOrigins()).containsExactly("https://h5.zdn.vn");
		assertThat(blankProps.allowedHeaders()).containsExactly(
			"Authorization",
			"Content-Type",
			"X-Client",
			"X-App-Version",
			"Idempotency-Key"
		);

		CorsProperties explicitlyEmptyOrigins = new CorsProperties(List.of(), List.of(), false);
		assertThat(explicitlyEmptyOrigins.allowedOrigins()).isEmpty();
		assertThat(explicitlyEmptyOrigins.allowedHeaders()).containsExactly(
			"Authorization",
			"Content-Type",
			"X-Client",
			"X-App-Version",
			"Idempotency-Key"
		);
	}

	@Test
	void rejectsWildcardOriginAndCredentialsEnabled() {
		assertThatThrownBy(() -> new CorsProperties(List.of("*"), null, false))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("wildcard");

		assertThatThrownBy(() -> new CorsProperties(List.of("https://h5.zdn.vn"), null, true))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("allow-credentials");
	}
}
