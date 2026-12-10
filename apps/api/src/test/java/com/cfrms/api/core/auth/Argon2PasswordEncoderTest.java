package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class Argon2PasswordEncoderTest {

	private final AuthConfiguration configuration = new AuthConfiguration();

	@Test
	void passwordEncoderHashesWithArgon2idAndVerifiesMatches() {
		PasswordEncoder encoder = configuration.passwordEncoder();
		String raw = "Correct-Horse-Battery-Staple-91!";

		String firstHash = encoder.encode(raw);
		String secondHash = encoder.encode(raw);

		assertThat(firstHash)
			.startsWith("$argon2id$")
			.isNotEqualTo(raw)
			.isNotEqualTo(secondHash);
		assertThat(encoder.matches(raw, firstHash)).isTrue();
		assertThat(encoder.matches(raw, secondHash)).isTrue();
		assertThat(encoder.matches("wrong-password", firstHash)).isFalse();
	}
}
