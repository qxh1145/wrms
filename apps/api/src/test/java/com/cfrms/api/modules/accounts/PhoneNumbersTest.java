package com.cfrms.api.modules.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PhoneNumbersTest {

	@Test
	void normalizesGraphNumbersToLocalZeroPrefix() {
		assertThat(PhoneNumbers.normalizeFromZalo("84901234567")).contains("0901234567");
		assertThat(PhoneNumbers.normalizeFromZalo("+84901234567")).contains("0901234567");
		assertThat(PhoneNumbers.normalizeFromZalo("0901234567")).contains("0901234567");
		assertThat(PhoneNumbers.normalizeFromZalo(" 84 901 234 567 ")).contains("0901234567");
	}

	@Test
	void rejectsUnexpectedGraphShapes() {
		assertThat(PhoneNumbers.normalizeFromZalo(null)).isEmpty();
		assertThat(PhoneNumbers.normalizeFromZalo("")).isEmpty();
		assertThat(PhoneNumbers.normalizeFromZalo("12345")).isEmpty();
		assertThat(PhoneNumbers.normalizeFromZalo("8490123456")).isEmpty();
		assertThat(PhoneNumbers.normalizeFromZalo("1901234567")).isEmpty();
	}
}
