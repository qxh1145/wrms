package com.cfrms.api.core.idempotency;

import java.util.List;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.BusinessException;

/**
 * Header and validation helpers for client-generated {@code Idempotency-Key} values (AD-19).
 */
public final class IdempotencyHeaders {

	public static final String HEADER_NAME = "Idempotency-Key";
	public static final int MAX_KEY_LENGTH = 128;

	private IdempotencyHeaders() {
	}

	public static String requireValidKey(String rawKey) {
		if (rawKey == null || rawKey.isBlank() || rawKey.length() > MAX_KEY_LENGTH) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				"Thiếu hoặc sai định dạng khóa Idempotency-Key.",
				List.of(new ApiErrorField(HEADER_NAME, "Khóa Idempotency-Key không được rỗng và tối đa 128 ký tự."))
			);
		}
		return rawKey;
	}
}
