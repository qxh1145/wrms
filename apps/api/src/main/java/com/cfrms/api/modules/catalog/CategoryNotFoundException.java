package com.cfrms.api.modules.catalog;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

final class CategoryNotFoundException extends BusinessException {

	CategoryNotFoundException() {
		super(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
	}
}
