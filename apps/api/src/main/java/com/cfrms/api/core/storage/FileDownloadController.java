package com.cfrms.api.core.storage;

import java.util.List;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Signed public-route image download endpoint (Story 0.10 / AD-14 rule 5).
 * Session authentication is intentionally bypassed; access is gated by HMAC signature,
 * expiry, deletion state, and hidden flag.
 */
@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "Files")
public class FileDownloadController {

	private final StorageService storageService;

	public FileDownloadController(StorageService storageService) {
		this.storageService = storageService;
	}

	@GetMapping("/{id}")
	@Operation(summary = "Download signed image", description = "Streams an image when the HMAC signature and expiration are valid.")
	public ResponseEntity<Resource> download(
			@PathVariable("id") UUID id,
			@RequestParam("expires") long expires,
			@RequestParam(value = "reveal", defaultValue = "0") int reveal,
			@RequestParam("sig") String sig) {
		if (reveal != 0 && reveal != 1) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("reveal", ApiErrorMessages.INVALID_PARAMETER))
			);
		}
		StorageService.DownloadableImage image = storageService.loadForDownload(id, expires, reveal == 1, sig);
		ByteArrayResource resource = new ByteArrayResource(image.bytes());
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType(image.contentType()))
			.contentLength(image.bytes().length)
			.cacheControl(CacheControl.noStore().mustRevalidate())
			.header(HttpHeaders.PRAGMA, "no-cache")
			.header("X-Content-Type-Options", "nosniff")
			.body(resource);
	}
}
