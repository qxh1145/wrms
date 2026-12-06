package com.cfrms.api.core.error;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;

/**
 * Central MVC exception mapping to {@link ApiError}. Does not catch {@link Error}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private final ApiErrorResponseWriter writer;

	public GlobalExceptionHandler(ApiErrorResponseWriter writer) {
		this.writer = writer;
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiError> handleBusiness(BusinessException ex) {
		return writer.toResponseEntity(ex.getCode(), ex.getMessage(), ex.getFields());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
		List<ApiErrorField> fields = ex.getBindingResult().getFieldErrors().stream()
			.map(this::toFieldError)
			.toList();
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ApiError> handleHandlerMethodValidation(HandlerMethodValidationException ex) {
		if (ex.isForReturnValue()) {
			log.error("Controller return-value validation failed", ex);
			return writer.toResponseEntity(ApiErrorCode.INTERNAL_ERROR, ApiErrorMessages.INTERNAL_ERROR);
		}
		List<ApiErrorField> fields = ex.getParameterValidationResults().stream()
			.flatMap(result -> result.getResolvableErrors().stream().map(error -> {
				String field = error instanceof FieldError fieldError
					? fieldError.getField()
					: result.getMethodParameter().getParameterName();
				String message = error.getDefaultMessage() != null
					? error.getDefaultMessage()
					: ApiErrorMessages.VALIDATION_FAILED;
				return new ApiErrorField(field != null ? field : "parameter", message);
			}))
			.toList();
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex) {
		if (isReturnValueConstraintViolation(ex)) {
			log.error("Controller return-value constraint validation failed", ex);
			return writer.toResponseEntity(ApiErrorCode.INTERNAL_ERROR, ApiErrorMessages.INTERNAL_ERROR);
		}
		List<ApiErrorField> fields = ex.getConstraintViolations().stream()
			.map(this::toConstraintField)
			.toList();
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex) {
		return writer.toResponseEntity(ApiErrorCode.MALFORMED_REQUEST, ApiErrorMessages.MALFORMED_REQUEST);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiError> handleMissingParameter(MissingServletRequestParameterException ex) {
		List<ApiErrorField> fields = List.of(new ApiErrorField(ex.getParameterName(), ApiErrorMessages.MISSING_PARAMETER));
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler(MissingServletRequestPartException.class)
	public ResponseEntity<ApiError> handleMissingPart(MissingServletRequestPartException ex) {
		List<ApiErrorField> fields = List.of(new ApiErrorField(ex.getRequestPartName(), ApiErrorMessages.MISSING_PARAMETER));
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler(MultipartException.class)
	public ResponseEntity<ApiError> handleMultipart(MultipartException ex) {
		if (ex instanceof MaxUploadSizeExceededException || ex.getCause() instanceof MaxUploadSizeExceededException) {
			return writer.toResponseEntity(ApiErrorCode.PAYLOAD_TOO_LARGE, ApiErrorMessages.PAYLOAD_TOO_LARGE);
		}
		return writer.toResponseEntity(ApiErrorCode.MALFORMED_REQUEST, ApiErrorMessages.MALFORMED_REQUEST);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		String name = ex.getName() != null ? ex.getName() : "parameter";
		List<ApiErrorField> fields = List.of(new ApiErrorField(name, ApiErrorMessages.INVALID_PARAMETER));
		return writer.toResponseEntity(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, fields);
	}

	@ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class })
	public ResponseEntity<ApiError> handleNotFound(Exception ex) {
		return writer.toResponseEntity(ApiErrorCode.NOT_FOUND, ApiErrorMessages.NOT_FOUND);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
		HttpHeaders headers = new HttpHeaders();
		Set<HttpMethod> methods = ex.getSupportedHttpMethods();
		if (methods != null && !methods.isEmpty()) {
			headers.setAllow(methods);
		}
		return writer.withHeaders(HttpStatus.METHOD_NOT_ALLOWED, headers, ApiErrorCode.METHOD_NOT_ALLOWED,
			ApiErrorMessages.METHOD_NOT_ALLOWED);
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
		HttpHeaders headers = new HttpHeaders();
		List<MediaType> supported = ex.getSupportedMediaTypes();
		if (supported != null && !supported.isEmpty()) {
			headers.setAccept(supported);
		}
		return writer.withHeaders(HttpStatus.UNSUPPORTED_MEDIA_TYPE, headers, ApiErrorCode.UNSUPPORTED_MEDIA_TYPE,
			ApiErrorMessages.UNSUPPORTED_MEDIA_TYPE);
	}

	@ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
	public ResponseEntity<ApiError> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
		return writer.toResponseEntity(ApiErrorCode.NOT_ACCEPTABLE, ApiErrorMessages.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex) {
		// HandlerMethodValidationException extends ResponseStatusException; keep the specific handler.
		if (ex instanceof HandlerMethodValidationException validationException) {
			return handleHandlerMethodValidation(validationException);
		}
		return writeSpringError(ex);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex) {
		return writer.toResponseEntity(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
		return writer.toResponseEntity(ApiErrorCode.FORBIDDEN, ApiErrorMessages.FORBIDDEN);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
		if (ex instanceof ErrorResponse error) {
			if (error.getStatusCode().is5xxServerError()) {
				log.error("Spring MVC request failed with status " + error.getStatusCode().value(), ex);
			}
			return writeSpringError(error);
		}
		log.error("Unhandled application exception", ex);
		return writer.toResponseEntity(ApiErrorCode.INTERNAL_ERROR, ApiErrorMessages.INTERNAL_ERROR);
	}

	private ResponseEntity<ApiError> writeSpringError(ErrorResponse error) {
		HttpStatusCode status = ApiErrorResponseWriter.resolveHttpStatus(error.getStatusCode().value());
		ApiErrorCode code = ApiErrorController.mapStatus(status.value());
		return writer.withHeaders(status, error.getHeaders(), code, ApiErrorMessages.forCode(code));
	}

	private ApiErrorField toFieldError(FieldError error) {
		String message = error.getDefaultMessage() != null ? error.getDefaultMessage() : ApiErrorMessages.VALIDATION_FAILED;
		return new ApiErrorField(error.getField(), message);
	}

	private ApiErrorField toConstraintField(ConstraintViolation<?> violation) {
		String path = violation.getPropertyPath() != null ? violation.getPropertyPath().toString() : "value";
		String message = violation.getMessage() != null ? violation.getMessage() : ApiErrorMessages.VALIDATION_FAILED;
		return new ApiErrorField(path, message);
	}

	/**
	 * Bean Validation executable return-value paths are {@code METHOD → RETURN_VALUE → …}.
	 */
	private static boolean isReturnValueConstraintViolation(ConstraintViolationException ex) {
		for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
			Path path = violation.getPropertyPath();
			if (path == null) {
				continue;
			}
			boolean sawMethod = false;
			for (Path.Node node : path) {
				if (node.getKind() == ElementKind.METHOD) {
					sawMethod = true;
				}
				else if (sawMethod && node.getKind() == ElementKind.RETURN_VALUE) {
					return true;
				}
			}
		}
		return false;
	}
}