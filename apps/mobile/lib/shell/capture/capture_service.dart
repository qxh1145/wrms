import 'dart:async';
import 'dart:io';
import 'dart:typed_data';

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

class FlutterCameraCapturePort implements CameraCapturePort {
  const FlutterCameraCapturePort({
    CameraController? controller,
    ResolutionPreset resolutionPreset = ResolutionPreset.high,
  })  : _controller = controller,
        _resolutionPreset = resolutionPreset;

  final CameraController? _controller;
  final ResolutionPreset _resolutionPreset;

  @override
  Future<Uint8List> takePicture() async {
    final provided = _controller;
    if (provided != null) {
      if (!provided.value.isInitialized) {
        await provided.initialize();
      }
      final file = await provided.takePicture();
      return file.readAsBytes();
    }

    final cameras = await availableCameras();
    if (cameras.isEmpty) {
      throw StateError('Không tìm thấy camera trên thiết bị.');
    }
    final preferred = cameras.firstWhere(
      (c) => c.lensDirection == CameraLensDirection.back,
      orElse: () => cameras.first,
    );
    final controller = CameraController(
      preferred,
      _resolutionPreset,
      enableAudio: false,
    );
    try {
      await controller.initialize();
      final file = await controller.takePicture();
      return await file.readAsBytes();
    } finally {
      await controller.dispose();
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
  @override
  Future<Uint8List> compressToJpeg(
    Uint8List input, {
    required int quality,
    int? maxWidth,
    int? maxHeight,
  }) {
    return FlutterImageCompress.compressWithList(
      input,
      minWidth: maxWidth ?? 1920,
      minHeight: maxHeight ?? 1080,
      quality: quality,
      format: CompressFormat.jpeg,
    );
  }
}

/// Camera / GPS / compress layer for Story 0.14 (A4).
///
/// Captures directly from the in-app camera (never accepts gallery bytes),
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

  /// Captures a photo in-app using the configured camera port (never from gallery).
  Future<CapturedImage> capture() => _captureWithCamera(_camera);

  /// Captures a photo in-app using an existing live [CameraController].
  Future<CapturedImage> captureWithController(CameraController controller) =>
      _captureWithCamera(FlutterCameraCapturePort(controller: controller));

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
