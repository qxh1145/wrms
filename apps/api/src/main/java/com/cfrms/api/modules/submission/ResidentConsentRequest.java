package com.cfrms.api.modules.submission;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for recording a resident's acceptance of the active consent version (Story 2.1).
 */
@Schema(name = "ResidentConsentRequest", description = "Accept the currently displayed consent version")
public record ResidentConsentRequest(
	@NotNull(message = "Phiên bản nội dung đồng ý là bắt buộc.")
	@Min(value = 1, message = "Phiên bản nội dung đồng ý phải lớn hơn hoặc bằng 1.")
	@Schema(description = "Consent version displayed to the resident", example = "1",
		requiredMode = Schema.RequiredMode.REQUIRED)
	Integer version
) {
}
