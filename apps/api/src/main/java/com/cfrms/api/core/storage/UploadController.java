package com.cfrms.api.core.storage;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.idempotency.IdempotencyHeaders;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Shared authenticated single-image upload endpoint (Story 0.10 / AD-14 rule 1, rule 4).
 */
@RestController
@RequestMapping("/api/v1/uploads")
@Tag(name = "Uploads")
public class UploadController {

	private final StorageService storageService;

	public UploadController(StorageService storageService) {
		this.storageService = storageService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Upload an image", description = "Validates, re-encodes without metadata, and stores a single image.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Image uploaded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = UploadResponse.class))),
		@ApiResponse(responseCode = "400", description = "Invalid file or metadata",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Forbidden role",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Idempotency-Key already used with a different image or metadata",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "413", description = "Image exceeds maximum upload size",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "415", description = "Unsupported image media type",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "429", description = "Rate limit or daily quota exceeded",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public UploadResponse upload(
			@AuthenticationPrincipal AuthenticatedActor actor,
			@RequestPart("file") MultipartFile file,
			@RequestParam(value = "source", required = false) String rawSource,
			@RequestParam(value = "capturedAt", required = false) String rawCapturedAt,
			@RequestParam(value = "lat", required = false) Double lat,
			@RequestParam(value = "lng", required = false) Double lng,
			@Parameter(description = "Client-generated key; retrying with the same key returns the original uploadId without storing a new file.")
			@RequestHeader(value = IdempotencyHeaders.HEADER_NAME, required = false) String idempotencyKey) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		List<ApiErrorField> errors = new ArrayList<>();
		ImageSource source = parseSource(rawSource, errors);
		Instant capturedAt = parseCapturedAt(rawCapturedAt, errors);
		validateCoordinates(lat, lng, errors);
		if (!errors.isEmpty()) {
			throw new BusinessException(ApiErrorCode.VALIDATION_FAILED, ApiErrorMessages.VALIDATION_FAILED, errors);
		}
		return storageService.upload(actor, file, source, capturedAt, lat, lng, idempotencyKey);
	}

	private static ImageSource parseSource(String rawSource, List<ApiErrorField> errors) {
		if (rawSource == null || rawSource.isBlank()) {
			errors.add(new ApiErrorField("source", ApiErrorMessages.MISSING_PARAMETER));
			return null;
		}
		try {
			return ImageSource.valueOf(rawSource.trim());
		}
		catch (IllegalArgumentException ex) {
			errors.add(new ApiErrorField("source", "Nguồn ảnh phải là CAMERA, WEB_CAPTURE hoặc LIBRARY."));
			return null;
		}
	}

	private static Instant parseCapturedAt(String rawCapturedAt, List<ApiErrorField> errors) {
		if (rawCapturedAt == null || rawCapturedAt.isBlank()) {
			return null;
		}
		try {
			return Instant.from(DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(rawCapturedAt.trim()));
		}
		catch (DateTimeParseException ex) {
			errors.add(new ApiErrorField("capturedAt", "Thời điểm chụp phải theo định dạng ISO-8601 UTC."));
			return null;
		}
	}

	private static void validateCoordinates(Double lat, Double lng, List<ApiErrorField> errors) {
		if ((lat != null && lng == null) || (lat == null && lng != null)) {
			errors.add(new ApiErrorField(lat == null ? "lat" : "lng", "Cần cung cấp đủ cả lat và lng."));
			return;
		}
		if (lat != null && (!Double.isFinite(lat) || lat < -90.0 || lat > 90.0)) {
			errors.add(new ApiErrorField("lat", ApiErrorMessages.INVALID_PARAMETER));
		}
		if (lng != null && (!Double.isFinite(lng) || lng < -180.0 || lng > 180.0)) {
			errors.add(new ApiErrorField("lng", ApiErrorMessages.INVALID_PARAMETER));
		}
	}
}
