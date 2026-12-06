package com.cfrms.api.integrations.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class InternalAiHealthProbeTest {

	@Test
	void servesCachedStatusWithoutCallingAiUntilRefresh() {
		AiRestClient aiRestClient = mock(AiRestClient.class);
		InternalAiHealthProbe probe = new InternalAiHealthProbe(aiRestClient);

		assertThat(probe.isAvailable()).isFalse();
		verifyNoInteractions(aiRestClient);

		when(aiRestClient.isReachable()).thenReturn(true);
		probe.refreshAvailability();

		assertThat(probe.isAvailable()).isTrue();
		assertThat(probe.isAvailable()).isTrue();
		verify(aiRestClient).isReachable();
	}

	@Test
	void refreshUpdatesCachedStatusWhenAiBecomesUnavailable() {
		AiRestClient aiRestClient = mock(AiRestClient.class);
		InternalAiHealthProbe probe = new InternalAiHealthProbe(aiRestClient);
		when(aiRestClient.isReachable()).thenReturn(true, false);

		probe.refreshAvailability();
		assertThat(probe.isAvailable()).isTrue();

		probe.refreshAvailability();
		assertThat(probe.isAvailable()).isFalse();
	}
}
