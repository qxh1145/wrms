package com.cfrms.api.core.error;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Replaces Boot's {@code BasicErrorController} so servlet error dispatches also return
 * {@link ApiError} instead of the default Spring JSON / Whitelabel body.
 * <p>
 * Preserves the original HTTP status from the servlet error attributes; the ApiError
 * {@code code} is chosen for the body and does not rewrite the status line.
 */
@Controller
public class ApiErrorController implements ErrorController {

	private final ApiErrorResponseWriter writer;

	public ApiErrorController(ApiErrorResponseWriter writer) {
		this.writer = writer;
	}

	@RequestMapping("${server.error.path:${error.path:/error}}")
	public ResponseEntity<ApiError> error(HttpServletRequest request) {
		int statusCode = resolveStatusCode(request);
		HttpStatusCode status = ApiErrorResponseWriter.resolveHttpStatus(statusCode);
		ApiErrorCode code = mapStatus(status.value());
		return writer.toResponseEntity(status, code, ApiErrorMessages.forCode(code));
	}

	private static int resolveStatusCode(HttpServletRequest request) {
		Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
		if (statusAttr instanceof Integer status) {
			return status;
		}
		if (statusAttr instanceof String text) {
			try {
				return Integer.parseInt(text);
			}
			catch (NumberFormatException ignored) {
				return 500;
			}
		}
		return 500;
	}

	static ApiErrorCode mapStatus(int status) {
		return switch (status) {
			case 400 -> ApiErrorCode.MALFORMED_REQUEST;
			case 401 -> ApiErrorCode.UNAUTHENTICATED;
			case 403 -> ApiErrorCode.FORBIDDEN;
			case 404 -> ApiErrorCode.NOT_FOUND;
			case 405 -> ApiErrorCode.METHOD_NOT_ALLOWED;
			case 406 -> ApiErrorCode.NOT_ACCEPTABLE;
			case 409 -> ApiErrorCode.CONFLICT;
			case 413 -> ApiErrorCode.PAYLOAD_TOO_LARGE;
			case 415 -> ApiErrorCode.UNSUPPORTED_MEDIA_TYPE;
			case 426 -> ApiErrorCode.APP_VERSION_TOO_OLD;
			case 429 -> ApiErrorCode.TOO_MANY_REQUESTS;
			default -> status >= 400 && status < 500 ? ApiErrorCode.CLIENT_ERROR : ApiErrorCode.INTERNAL_ERROR;
		};
	}
}
