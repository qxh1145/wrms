package com.cfrms.api.core.storage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Component;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;

import net.coobird.thumbnailator.Thumbnails;

/**
 * Validates image content via magic bytes/ImageIO, enforces byte and pixel bounds, applies
 * EXIF orientation, and re-encodes without metadata via Thumbnailator (Story 0.10 / AD-14 rule 1).
 */
@Component
class ImageProcessor {

	ProcessedImage process(byte[] rawBytes, long maxUploadSizeBytes, long maxImagePixels) {
		return process(rawBytes, maxUploadSizeBytes, maxImagePixels, null);
	}

	/**
	 * When {@code maxDimension} is non-null, downscales images whose width or height exceeds
	 * {@code maxDimension} to fit within {@code maxDimension x maxDimension} while keeping
	 * aspect ratio. Images already within bounds are never upscaled.
	 */
	ProcessedImage process(byte[] rawBytes, long maxUploadSizeBytes, long maxImagePixels, Integer maxDimension) {
		if (maxDimension != null && maxDimension <= 0) {
			throw new IllegalArgumentException("maxDimension must be positive");
		}
		if (rawBytes == null || rawBytes.length == 0) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("file", "File ảnh không được rỗng."))
			);
		}
		if (rawBytes.length > maxUploadSizeBytes) {
			throw new BusinessException(ApiErrorCode.PAYLOAD_TOO_LARGE, ApiErrorMessages.PAYLOAD_TOO_LARGE);
		}

		DetectedFormat detected = detectAndCheckBounds(rawBytes, maxImagePixels);
		boolean shouldResize = maxDimension != null
			&& (detected.width() > maxDimension || detected.height() > maxDimension);
		byte[] reencodedBytes;
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream(Math.min(rawBytes.length, 65_536));
			var builder = Thumbnails.of(new ByteArrayInputStream(rawBytes));
			if (shouldResize) {
				builder.size(maxDimension, maxDimension).keepAspectRatio(true);
			}
			else {
				builder.scale(1.0);
			}
			builder
				.useExifOrientation(true)
				.outputFormat(detected.thumbnailatorFormat())
				.toOutputStream(out);
			reencodedBytes = out.toByteArray();
		}
		catch (IOException | RuntimeException ex) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("file", "Không thể xử lý file ảnh."))
			);
		}

		if (reencodedBytes.length == 0) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("file", "File ảnh không hợp lệ."))
			);
		}
		if (reencodedBytes.length > maxUploadSizeBytes) {
			throw new BusinessException(ApiErrorCode.PAYLOAD_TOO_LARGE, ApiErrorMessages.PAYLOAD_TOO_LARGE);
		}

		Dimensions finalDimensions = readDimensions(reencodedBytes);
		return new ProcessedImage(
			reencodedBytes,
			detected.contentType(),
			detected.extension(),
			finalDimensions.width(),
			finalDimensions.height()
		);
	}

	private static DetectedFormat detectAndCheckBounds(byte[] rawBytes, long maxImagePixels) {
		try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(rawBytes))) {
			if (iis == null) {
				throw new BusinessException(ApiErrorCode.UNSUPPORTED_MEDIA_TYPE, ApiErrorMessages.UNSUPPORTED_MEDIA_TYPE);
			}
			Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
			if (!readers.hasNext()) {
				throw new BusinessException(ApiErrorCode.UNSUPPORTED_MEDIA_TYPE, ApiErrorMessages.UNSUPPORTED_MEDIA_TYPE);
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(iis, true, true);
				String format = reader.getFormatName() != null
					? reader.getFormatName().toLowerCase(Locale.ROOT)
					: "";
				DetectedFormat detected = switch (format) {
					case "jpeg", "jpg" -> new DetectedFormat("image/jpeg", "jpg", "jpg", 0, 0);
					case "png" -> new DetectedFormat("image/png", "png", "png", 0, 0);
					default -> throw new BusinessException(
						ApiErrorCode.UNSUPPORTED_MEDIA_TYPE,
						ApiErrorMessages.UNSUPPORTED_MEDIA_TYPE
					);
				};
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				if (width <= 0 || height <= 0) {
					throw new BusinessException(
						ApiErrorCode.VALIDATION_FAILED,
						ApiErrorMessages.VALIDATION_FAILED,
						List.of(new ApiErrorField("file", "Kích thước ảnh không hợp lệ."))
					);
				}
				if ((long) width * (long) height > maxImagePixels) {
					throw new BusinessException(
						ApiErrorCode.VALIDATION_FAILED,
						ApiErrorMessages.VALIDATION_FAILED,
						List.of(new ApiErrorField("file", "Số điểm ảnh vượt quá giới hạn cho phép."))
					);
				}
				return new DetectedFormat(detected.contentType(), detected.extension(), detected.thumbnailatorFormat(), width, height);
			}
			finally {
				reader.dispose();
			}
		}
		catch (BusinessException ex) {
			throw ex;
		}
		catch (IOException | RuntimeException ex) {
			throw new BusinessException(
				ApiErrorCode.VALIDATION_FAILED,
				ApiErrorMessages.VALIDATION_FAILED,
				List.of(new ApiErrorField("file", "File ảnh bị lỗi hoặc không đọc được."))
			);
		}
	}

	private static Dimensions readDimensions(byte[] imageBytes) {
		try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(imageBytes))) {
			if (iis == null) {
				throw new IllegalStateException("Re-encoded image stream is null");
			}
			Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
			if (!readers.hasNext()) {
				throw new IllegalStateException("Re-encoded image has no readable ImageIO format");
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(iis, true, true);
				return new Dimensions(reader.getWidth(0), reader.getHeight(0));
			}
			finally {
				reader.dispose();
			}
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to read dimensions of re-encoded image", ex);
		}
	}

	private record DetectedFormat(String contentType, String extension, String thumbnailatorFormat, int width, int height) {
	}

	private record Dimensions(int width, int height) {
	}

	record ProcessedImage(byte[] bytes, String contentType, String extension, int width, int height) {
	}
}
