import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_image_compress/flutter_image_compress.dart';
import 'package:geolocator/geolocator.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';
import 'package:uuid/uuid.dart';

import 'captured_image.dart';

/// Platform-agnostic ports so business code never imports Android-only APIs (A2).
abstract class LocationPort {
  Future<({double lat, double lng})> currentPosition();
}

abstract class ImageCompressorPort {
  Future<Uint8List> compressToJpeg(Uint8List input, {required int quality});
}

abstract class CaptureClock {
  DateTime now();
}

class SystemCaptureClock implements CaptureClock {
  @override
  DateTime now() => DateTime.now().toUtc();
}

class GeolocatorLocationPort implements LocationPort {
  @override
  Future<({double lat, double lng})> currentPosition() async {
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
    final position = await Geolocator.getCurrentPosition(
      locationSettings: const LocationSettings(
        accuracy: LocationAccuracy.high,
      ),
    );
    return (lat: position.latitude, lng: position.longitude);
  }
}

class FlutterImageCompressorPort implements ImageCompressorPort {
  @override
  Future<Uint8List> compressToJpeg(Uint8List input, {required int quality}) {
    return FlutterImageCompress.compressWithList(
      input,
      quality: quality,
      format: CompressFormat.jpeg,
    );
  }
}

/// Camera / GPS / compress layer for Story 0.14 (A4).
///
/// UI and Minh chứng submit flow belong to Story 8.1. Callers supply raw camera
/// bytes (from `camera` plugin) so this class stays free of Android-only APIs.
class CaptureService {
  CaptureService({
    LocationPort? location,
    ImageCompressorPort? compressor,
    CaptureClock? clock,
    Future<Directory> Function()? temporaryDirectory,
  })  : _location = location ?? GeolocatorLocationPort(),
        _compressor = compressor ?? FlutterImageCompressorPort(),
        _clock = clock ?? SystemCaptureClock(),
        _temporaryDirectory = temporaryDirectory ?? getTemporaryDirectory;

  final LocationPort _location;
  final ImageCompressorPort _compressor;
  final CaptureClock _clock;
  final Future<Directory> Function() _temporaryDirectory;
  final _uuid = const Uuid();

  /// Processes a frame taken in-app (never from the gallery).
  Future<CapturedImage> processCapturedBytes(Uint8List bytes) async {
    final position = await _location.currentPosition();
    final capturedAt = _clock.now();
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
    var quality = 85;
    var output = await _compressor.compressToJpeg(input, quality: quality);
    while (output.length > CapturedImage.maxBytes && quality > 20) {
      quality -= 10;
      output = await _compressor.compressToJpeg(input, quality: quality);
    }
    if (output.length > CapturedImage.maxBytes) {
      throw StateError(
        'Không nén được ảnh xuống tối đa ${CapturedImage.maxBytes} byte.',
      );
    }
    return output;
  }
}
