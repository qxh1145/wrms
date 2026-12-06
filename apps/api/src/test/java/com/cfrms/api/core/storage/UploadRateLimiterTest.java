package com.cfrms.api.core.storage;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

class UploadRateLimiterTest {

	@Test
	void enforcesPerUserBucketCapacityAndIsolatesUsers() {
		UploadRateLimiter limiter = new UploadRateLimiter(new StorageProperties(Path.of("./data/uploads"), 2));
		UUID userA = UUID.randomUUID();
		UUID userB = UUID.randomUUID();

		limiter.consumeOrThrow(userA);
		limiter.consumeOrThrow(userA);
		assertThatThrownBy(() -> limiter.consumeOrThrow(userA))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.TOO_MANY_REQUESTS);

		// Separate user retains full capacity
		limiter.consumeOrThrow(userB);
		limiter.consumeOrThrow(userB);
	}
}
