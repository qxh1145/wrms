import 'dart:async';
import 'dart:io';
import 'dart:math' as math;
import 'dart:typed_data';
import 'dart:ui' as ui;

import 'package:camera/camera.dart';
import 'package:flutter_image_compress/flutter_image_compress.dart';
import 'package:geolocator/geolocator.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';
import 'package:uuid/uuid.dart';

import 'captured_image.dart';

/// Platform-agnostic ports so business code never imports Android-only APIs (A2).
abstract class CameraCapturePort {
  Future<Uint8List> takePicture();
}

abstract class LocationPort {
  Future<({double lat, double lng})> currentPosition();
}

abstract class ImageCompressorPort {
  Future<Uint8List> compressToJpeg(
    Uint8List input, {
    required int quality,
    int? maxWidth,
    int? maxHeight,
  });
}

abstract class CaptureClock {
  DateTime now();
}

class SystemCaptureClock implements CaptureClock {
  @override
  DateTime now() => DateTime.now().toUtc();
}

/// Fits [srcWidth]×[srcHeight] inside [maxWidth]×[maxHeight] without upscaling.
///
/// Used so both edges stay within the limit — unlike passing the same values
/// straight into `flutter_image_compress` `minWidth`/`minHeight`, which can
/// leave the longer edge oversized (e.g. 4000×3000 → 2560×1920 at step 1920).
({int width, int height}) fitWithinMax({
  required int srcWidth,
  required int srcHeight,
  required int maxWidth,
  required int maxHeight,
}) {
  if (srcWidth <= 0 || srcHeight <= 0) {
    return (width: 1, height: 1);
  }
  final scale = math.min(
    1.0,
    math.min(maxWidth / srcWidth, maxHeight / srcHeight),
  );
  return (
    width: math.max(1, (srcWidth * scale).round()),
    height: math.max(1, (srcHeight * scale).round()),
  );
}

String cameraPermissionMessage(CameraException error) {
  final code = error.code.toLowerCase();
  if (code.contains('accessdenied') ||
      code.contains('access_denied') ||
      code.contains('permission') ||
      (code.contains('camera') && code.contains('denied'))) {
    return 'Chưa có quyền camera; vui lòng cấp quyền trong cài đặt để chụp Minh chứng.';
  }
  return error.description?.trim().isNotEmpty == true
      ? 'Không mở được camera: ${error.description}'
      : 'Không mở được camera (${error.code}).';
}

/// Captures only through a live [CameraController] that the UI already shows
/// in a preview (so officers can frame the shot and AE/AF can settle).
class FlutterCameraCapturePort implements CameraCapturePort {
  const FlutterCameraCapturePort({
    this.controller,
    this.settleDuration = const Duration(milliseconds: 700),
  });

  final CameraController? controller;
  final Duration settleDuration;

  @override
  Future<Uint8List> takePicture() async {
    final live = controller;
    if (live == null) {
      throw StateError(
        'Cần màn hình xem trước camera trước khi chụp; '
        'dùng CaptureService.captureWithController với CameraController đã mở preview.',
      );
    }
    try {
      if (!live.value.isInitialized) {
        await live.initialize();
      }
      // Let auto-exposure / autofocus settle after the preview is live.
      if (settleDuration > Duration.zero) {
        await Future<void>.delayed(settleDuration);
      }
      try {
        await live.setFocusMode(FocusMode.auto);
        await live.setExposureMode(ExposureMode.auto);
      } on CameraException {
        // Some devices reject mode changes; still allow the shutter.
      }
      final file = await live.takePicture();
      return await file.readAsBytes();
    } on CameraException catch (error) {
      throw StateError(cameraPermissionMessage(error));
    }
  }
}

class GeolocatorLocationPort implements LocationPort {
  const GeolocatorLocationPort({
    Duration timeout = const Duration(seconds: 15),
  }) : _timeout = timeout;

  final Duration _timeout;

  @override
  Future<({double lat, double lng})> currentPosition() async {
    final serviceEnabled = await Geolocator.isLocationServiceEnabled();
    if (!serviceEnabled) {
      throw StateError(
        'Dịch vụ vị trí (GPS) đang tắt; vui lòng bật GPS để chụp Minh chứng.',
      );
    }
    final permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied) {
      final requested = await Geolocator.requestPermission();
      if (requested == LocationPermission.denied ||
          requested == LocationPermission.deniedForever) {
        throw StateError('Chưa có quyền vị trí; không thể chụp Minh chứng.');
      }
    }
    if (permission == LocationPermission.deniedForever) {
      throw StateError('Quyền vị trí bị từ chối vĩnh viễn.');
    }
    try {
      final position = await Geolocator.getCurrentPosition(
        locationSettings: LocationSettings(
          accuracy: LocationAccuracy.high,
          timeLimit: _timeout,
        ),
      ).timeout(_timeout);
      return (lat: position.latitude, lng: position.longitude);
    } on LocationServiceDisabledException {
      throw StateError(
        'Dịch vụ vị trí (GPS) đang tắt; vui lòng bật GPS để chụp Minh chứng.',
      );
    } on TimeoutException {
      throw StateError(
        'Hết thời gian chờ GPS; vui lòng thử lại ở nơi bắt sóng tốt hơn.',
      );
    }
  }
}

class FlutterImageCompressorPort implements ImageCompressorPort {
  FlutterImageCompressorPort({
    Future<({int width, int height})> Function(Uint8List bytes)? decodeSize,
    Future<Uint8List> Function(
      Uint8List input, {
      required int minWidth,
      required int minHeight,
      required int quality,
    })? compress,
  })  : _decodeSize = decodeSize ?? decodeImagePixelSize,
        _compress = compress ?? _defaultCompress;

  final Future<({int width, int height})> Function(Uint8List bytes) _decodeSize;
  final Future<Uint8List> Function(
    Uint8List input, {
    required int minWidth,
    required int minHeight,
    required int quality,
  }) _compress;

  static Future<Uint8List> _defaultCompress(
    Uint8List input, {
    required int minWidth,
    required int minHeight,
    required int quality,
  }) {
    return FlutterImageCompress.compressWithList(
      input,
      minWidth: minWidth,
      minHeight: minHeight,
      quality: quality,
      format: CompressFormat.jpeg,
    );
  }

  @override
  Future<Uint8List> compressToJpeg(
    Uint8List input, {
    required int quality,
    int? maxWidth,
    int? maxHeight,
  }) async {
    final maxW = maxWidth ?? 1920;
    final maxH = maxHeight ?? 1080;
    final size = await _decodeSize(input);
    final fitted = fitWithinMax(
      srcWidth: size.width,
      srcHeight: size.height,
      maxWidth: maxW,
      maxHeight: maxH,
    );
    // Pass already-fitted targets so the plugin's min(scaleW, scaleH)
    // cannot leave one edge larger than the requested max box.
    return _compress(
      input,
      minWidth: fitted.width,
      minHeight: fitted.height,
      quality: quality,
    );
  }
}

Future<({int width, int height})> decodeImagePixelSize(Uint8List bytes) async {
  final codec = await ui.instantiateImageCodec(bytes);
  final frame = await codec.getNextFrame();
  final size = (width: frame.image.width, height: frame.image.height);
  frame.image.dispose();
  return size;
}

/// Camera / GPS / compress layer for Story 0.14 (A4).
///
/// Captures through an in-app preview [CameraController] (never gallery bytes),
/// stamps `capturedAt` at shutter time, tags GPS, and compresses ≤ 2 MB.
class CaptureService {
  CaptureService({
    CameraCapturePort? camera,
    LocationPort? location,
    ImageCompressorPort? compressor,
    CaptureClock? clock,
    Future<Directory> Function()? temporaryDirectory,
  })  : _camera = camera ?? const FlutterCameraCapturePort(),
        _location = location ?? const GeolocatorLocationPort(),
        _compressor = compressor ?? FlutterImageCompressorPort(),
        _clock = clock ?? SystemCaptureClock(),
        _temporaryDirectory = temporaryDirectory ?? getTemporaryDirectory;

  static const List<int> _dimensionSteps = [1920, 1280, 960, 640, 480];
  static const List<int> _qualitySteps = [85, 70, 55, 40, 25];

  final CameraCapturePort _camera;
  final LocationPort _location;
  final ImageCompressorPort _compressor;
  final CaptureClock _clock;
  final Future<Directory> Function() _temporaryDirectory;
  final _uuid = const Uuid();

  /// Captures via the configured camera port.
  ///
  /// Default port requires a live preview controller — prefer
  /// [captureWithController] from feature UI.
  Future<CapturedImage> capture() => _captureWithCamera(_camera);

  /// Captures using an existing preview [CameraController] (framing + AE/AF).
  Future<CapturedImage> captureWithController(
    CameraController controller, {
    Duration settleDuration = const Duration(milliseconds: 700),
  }) =>
      _captureWithCamera(
        FlutterCameraCapturePort(
          controller: controller,
          settleDuration: settleDuration,
        ),
      );

  Future<CapturedImage> _captureWithCamera(CameraCapturePort camera) async {
    final bytes = await camera.takePicture();
    final capturedAt = _clock.now();
    final position = await _location.currentPosition();
    final compressed = await _compressUnderLimit(bytes);
    final dir = await _temporaryDirectory();
    final file = File(p.join(dir.path, 'capture_${_uuid.v4()}.jpg'));
    await file.writeAsBytes(compressed, flush: true);
    return CapturedImage(
      file: file,
      capturedAt: capturedAt,
      lat: position.lat,
      lng: position.lng,
      byteLength: compressed.length,
    );
  }

  Future<Uint8List> _compressUnderLimit(Uint8List input) async {
    late Uint8List output;
    for (final maxDim in _dimensionSteps) {
      for (final quality in _qualitySteps) {
        output = await _compressor.compressToJpeg(
          input,
          quality: quality,
          maxWidth: maxDim,
          maxHeight: maxDim,
        );
        if (output.length <= CapturedImage.maxBytes) {
          return output;
        }
      }
    }
    throw StateError(
      'Không nén được ảnh xuống tối đa ${CapturedImage.maxBytes} byte.',
    );
  }
}
