package com.cfrms.api.modules.accounts;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.integrations.zalo.ZaloGraphClient;
import com.cfrms.api.integrations.zalo.ZaloIdentityResult;
import com.cfrms.api.integrations.zalo.ZaloPhoneResult;

/**
 * First-time ZALO resident registration (Story 1.9). Graph calls run outside the DB transaction.
 * SELF_ENTRY is deferred: this use case only accepts the ZALO request shape.
 */
@Service
public class ResidentPhoneUseCase {

	private final ZaloGraphClient zaloGraphClient;
	private final ResidentPhoneCommitUseCase commitUseCase;

	ResidentPhoneUseCase(ZaloGraphClient zaloGraphClient, ResidentPhoneCommitUseCase commitUseCase) {
		this.zaloGraphClient = zaloGraphClient;
		this.commitUseCase = commitUseCase;
	}

	public ResidentPhoneResponse register(AuthenticatedActor actor, ResidentPhoneRequest request) {
		if (request == null) {
			throw new BusinessException(ApiErrorCode.MALFORMED_REQUEST, ApiErrorMessages.MALFORMED_REQUEST);
		}
		validateZaloShape(request);

		UserEntity user = commitUseCase.requireResident(actor.userId());
		if (user.getRegisteredAt() != null) {
			return ResidentPhoneCommitUseCase.snapshot(user);
		}

		String sessionZaloId = user.getZaloId();
		if (sessionZaloId == null || sessionZaloId.isBlank()) {
			throw new BusinessException(ApiErrorCode.ZALO_PHONE_TOKEN_INVALID, ApiErrorMessages.ZALO_PHONE_TOKEN_INVALID);
		}

		ZaloIdentityResult identity = zaloGraphClient.fetchUserId(request.accessToken());
		switch (identity) {
			case ZaloIdentityResult.InvalidToken ignored -> throw new BusinessException(
				ApiErrorCode.ZALO_PHONE_TOKEN_INVALID,
				ApiErrorMessages.ZALO_PHONE_TOKEN_INVALID
			);
			case ZaloIdentityResult.Unavailable ignored -> throw new BusinessException(
				ApiErrorCode.ZALO_UNAVAILABLE,
				ApiErrorMessages.ZALO_UNAVAILABLE
			);
			case ZaloIdentityResult.Verified verified -> {
				if (!sessionZaloId.equals(verified.zaloId())) {
					throw new BusinessException(
						ApiErrorCode.ZALO_PHONE_TOKEN_INVALID,
						ApiErrorMessages.ZALO_PHONE_TOKEN_INVALID
					);
				}
			}
		}

		ZaloPhoneResult phoneResult = zaloGraphClient.fetchPhoneNumber(request.accessToken(), request.phoneToken());
		return switch (phoneResult) {
			case ZaloPhoneResult.InvalidToken ignored -> throw new BusinessException(
				ApiErrorCode.ZALO_PHONE_TOKEN_INVALID,
				ApiErrorMessages.ZALO_PHONE_TOKEN_INVALID
			);
			case ZaloPhoneResult.Unavailable ignored -> throw new BusinessException(
				ApiErrorCode.ZALO_UNAVAILABLE,
				ApiErrorMessages.ZALO_UNAVAILABLE
			);
			case ZaloPhoneResult.Verified verified -> {
				String normalized = PhoneNumbers.normalizeFromZalo(verified.rawNumber())
					.orElseThrow(() -> new BusinessException(
						ApiErrorCode.ZALO_UNAVAILABLE,
						ApiErrorMessages.ZALO_UNAVAILABLE
					));
				yield commitUseCase.registerIfUnregistered(actor.userId(), normalized, true);
			}
		};
	}

	private static void validateZaloShape(ResidentPhoneRequest request) {
		List<ApiErrorField> fields = new ArrayList<>();
		if (request.phone() != null && !request.phone().isBlank()) {
			fields.add(new ApiErrorField("phone", "Phương án ZALO không nhận số điện thoại gửi thẳng."));
		}
		if (request.accessToken() == null || request.accessToken().isBlank()) {
			fields.add(new ApiErrorField("accessToken", "Thiếu accessToken Zalo."));
		}
		if (request.phoneToken() == null || request.phoneToken().isBlank()) {
			fields.add(new ApiErrorField("phoneToken", "Thiếu token số điện thoại."));
		}
		if (!fields.isEmpty()) {
			throw new BusinessException(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
		}
	}
}
