package com.cfrms.api.core.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.settings.SettingKey;
import com.cfrms.api.core.settings.SettingsService;

class LoginRateLimiterTest {

	@Test
	void enforcesConfiguredPerIpLimitAndRebuildsWhenSettingChangesUpOrDown() {
		SettingsService settingsService = mock(SettingsService.class);
		when(settingsService.getInt(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE)).thenReturn(2);

		LoginRateLimiter limiter = new LoginRateLimiter(settingsService);

		assertThatCode(() -> {
			limiter.consumeOrThrow("203.0.113.10");
			limiter.consumeOrThrow("203.0.113.10");
		}).doesNotThrowAnyException();

		assertThatThrownBy(() -> limiter.consumeOrThrow("203.0.113.10"))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.TOO_MANY_REQUESTS);

		// Separate IP has its own bucket.
		assertThatCode(() -> limiter.consumeOrThrow("203.0.113.11")).doesNotThrowAnyException();

		// Increasing limit rebuilds bucket with updated capacity.
		when(settingsService.getInt(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE)).thenReturn(5);
		assertThatCode(() -> limiter.consumeOrThrow("203.0.113.10")).doesNotThrowAnyException();

		// Decreasing limit rebuilds bucket to tighter capacity.
		when(settingsService.getInt(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE)).thenReturn(1);
		assertThatCode(() -> limiter.consumeOrThrow("203.0.113.12")).doesNotThrowAnyException();
		assertThatThrownBy(() -> limiter.consumeOrThrow("203.0.113.12"))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.TOO_MANY_REQUESTS);

		// Non-positive setting value fails fast.
		when(settingsService.getInt(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE)).thenReturn(0);
		assertThatThrownBy(() -> limiter.consumeOrThrow("203.0.113.13"))
			.isInstanceOf(IllegalStateException.class);
	}
}
