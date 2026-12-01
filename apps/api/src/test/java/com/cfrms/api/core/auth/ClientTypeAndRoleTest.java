package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClientTypeAndRoleTest {

	@Test
	void roleMapsToExpectedClientTypePerAd5() {
		assertThat(Role.RESIDENT.expectedClientType()).isEqualTo(ClientType.MINI_APP);
		assertThat(Role.TASK_ASSIGNEE.expectedClientType()).isEqualTo(ClientType.MOBILE);
		assertThat(Role.WARD_OFFICER.expectedClientType()).isEqualTo(ClientType.WEB);
		assertThat(Role.WARD_LEADER.expectedClientType()).isEqualTo(ClientType.WEB);
		assertThat(Role.ADMIN.expectedClientType()).isEqualTo(ClientType.WEB);
	}

	@Test
	void wireValuesResolveCaseSpecifically() {
		assertThat(ClientType.fromWireValue("web")).contains(ClientType.WEB);
		assertThat(ClientType.fromWireValue("mini_app")).contains(ClientType.MINI_APP);
		assertThat(ClientType.fromWireValue("mobile")).contains(ClientType.MOBILE);
		assertThat(ClientType.fromWireValue("WEB")).isEmpty();
		assertThat(ClientType.fromWireValue("unknown")).isEmpty();
		assertThat(ClientType.fromWireValue(null)).isEmpty();
		assertThat(ClientType.fromWireValue(" ")).isEmpty();
	}

	@Test
	void wrongPlatformMessagesContainExpectedPlatformName() {
		assertThat(ClientType.WEB.wrongPlatformMessage()).contains("web");
		assertThat(ClientType.MINI_APP.wrongPlatformMessage()).contains("Zalo Mini App");
		assertThat(ClientType.MOBILE.wrongPlatformMessage()).contains("app mobile");
	}
}
