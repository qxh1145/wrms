package com.cfrms.api.core.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

class ImageProcessorTest {

	private final ImageProcessor processor = new ImageProcessor();

	@Test
	void rotatesExifOrientedJpegAndStripsAllAppMarkers() throws Exception {
		byte[] baseJpeg = createJpeg(40, 20);
		byte[] jpegWithExifAndGps = injectExifOrientation6AndGps(baseJpeg);

		ImageProcessor.ProcessedImage processed = processor.process(jpegWithExifAndGps, 10L * 1024 * 1024, 25_000_000L);

		assertThat(processed.contentType()).isEqualTo("image/jpeg");
		// Original 40x20 with EXIF Orientation 6 (90 deg CW) becomes 20x40 after rotation.
		assertThat(processed.width()).isEqualTo(20);
		assertThat(processed.height()).isEqualTo(40);
		assertThat(containsApp1Marker(processed.bytes())).isFalse();
	}

	@Test
	void acceptsValidPngAndPreservesDimensions() throws Exception {
		BufferedImage img = new BufferedImage(12, 8, BufferedImage.TYPE_INT_ARGB);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "png", out);

		ImageProcessor.ProcessedImage processed = processor.process(out.toByteArray(), 10L * 1024 * 1024, 25_000_000L);
		assertThat(processed.contentType()).isEqualTo("image/png");
		assertThat(processed.width()).isEqualTo(12);
		assertThat(processed.height()).isEqualTo(8);
	}

	@Test
	void rejectsNonImageContentOversizedPayloadAndExcessivePixels() throws Exception {
		assertThatThrownBy(() -> processor.process(new byte[0], 1024, 1000))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.VALIDATION_FAILED);

		assertThatThrownBy(() -> processor.process("not-an-image".getBytes(StandardCharsets.UTF_8), 1024, 1000))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNSUPPORTED_MEDIA_TYPE);

		byte[] smallJpeg = createJpeg(20, 20);
		assertThatThrownBy(() -> processor.process(smallJpeg, 10, 1000))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.PAYLOAD_TOO_LARGE);

		assertThatThrownBy(() -> processor.process(smallJpeg, 1024 * 1024, 100))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.VALIDATION_FAILED);
	}

	@Test
	void downscalesLargerImagesKeepingAspectRatioAndNeverUpscalesSmallerImages() throws Exception {
		long maxBytes = 10L * 1024 * 1024;
		long maxPixels = 25_000_000L;

		byte[] landscape = createJpeg(1000, 600);
		ImageProcessor.ProcessedImage resizedLandscape = processor.process(landscape, maxBytes, maxPixels, 512);
		assertThat(resizedLandscape.width()).isEqualTo(512);
		assertThat(resizedLandscape.height()).isEqualTo(307);

		byte[] portrait = createJpeg(600, 1000);
		ImageProcessor.ProcessedImage resizedPortrait = processor.process(portrait, maxBytes, maxPixels, 512);
		assertThat(resizedPortrait.width()).isEqualTo(307);
		assertThat(resizedPortrait.height()).isEqualTo(512);

		ImageProcessor.ProcessedImage originalLandscape = processor.process(landscape, maxBytes, maxPixels, null);
		assertThat(originalLandscape.width()).isEqualTo(1000);
		assertThat(originalLandscape.height()).isEqualTo(600);

		BufferedImage smallImg = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
		ByteArrayOutputStream smallOut = new ByteArrayOutputStream();
		ImageIO.write(smallImg, "png", smallOut);
		ImageProcessor.ProcessedImage notUpscaled = processor.process(smallOut.toByteArray(), maxBytes, maxPixels, 512);
		assertThat(notUpscaled.width()).isEqualTo(200);
		assertThat(notUpscaled.height()).isEqualTo(100);

		assertThatThrownBy(() -> processor.process(landscape, maxBytes, maxPixels, 0))
			.isInstanceOf(IllegalArgumentException.class);
	}

	private static byte[] createJpeg(int width, int height) throws Exception {
		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.BLUE);
		g.fillRect(0, 0, width, height);
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "jpg", out);
		// Verify ImageIO created a readable JPEG
		try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(out.toByteArray()))) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
			assertThat(readers.hasNext()).isTrue();
		}
		return out.toByteArray();
	}

	/**
	 * Injects a minimal valid TIFF/EXIF APP1 segment right after JPEG SOI (0xFFD8)
	 * containing Orientation = 6 (90 deg CW) and a GPS IFD pointer tag.
	 */
	private static byte[] injectExifOrientation6AndGps(byte[] jpeg) {
		// Big-endian TIFF header + IFD0 with 2 entries (0x0112 Orientation=6, 0x8825 GPSInfo)
		byte[] exifPayload = new byte[] {
			'E', 'x', 'i', 'f', 0x00, 0x00,
			'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08, // TIFF header -> IFD0 at offset 8
			0x00, 0x02,                                     // 2 IFD0 entries
			0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01, 0x00, 0x06, 0x00, 0x00, // Orientation=6
			(byte) 0x88, 0x25, 0x00, 0x04, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x26, // GPS IFD @ 38
			0x00, 0x00, 0x00, 0x00,                         // next IFD = 0
			0x00, 0x01,                                     // GPS IFD: 1 entry
			0x00, 0x01, 0x00, 0x02, 0x00, 0x00, 0x00, 0x02, 'N', 0x00, 0x00, 0x00, // GPSLatitudeRef='N'
			0x00, 0x00, 0x00, 0x00                          // next IFD = 0
		};
		int app1Length = exifPayload.length + 2;
		ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length + app1Length + 2);
		out.write(jpeg[0]);
		out.write(jpeg[1]);
		out.write(0xFF);
		out.write(0xE1);
		out.write((app1Length >> 8) & 0xFF);
		out.write(app1Length & 0xFF);
		out.write(exifPayload, 0, exifPayload.length);
		out.write(jpeg, 2, jpeg.length - 2);
		return out.toByteArray();
	}

	private static boolean containsApp1Marker(byte[] jpeg) {
		for (int i = 0; i < jpeg.length - 1; i++) {
			if ((jpeg[i] & 0xFF) == 0xFF && (jpeg[i + 1] & 0xFF) == 0xE1) {
				return true;
			}
		}
		return false;
	}
}
