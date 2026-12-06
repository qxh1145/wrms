import 'dart:io';
import 'dart:typed_data';

import 'package:camera/camera.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/capture/capture_service.dart';
import 'package:wrms/shell/capture/captured_image.dart';

class _FakeCamera implements CameraCapturePort {
  _FakeCamera(this.bytes, {this.onTakePicture});

  final Uint8List bytes;
  final void Function()? onTakePicture;

  @override
  Future<Uint8List> takePicture() async {
    onTakePicture?.call();
    return bytes;
  }
}

class _FixedLocation implements LocationPort {
  _FixedLocation({this.onCurrentPosition});

  final Future<void> Function()? onCurrentPosition;

  @override
  Future<({double lat, double lng})> currentPosition() async {
    await onCurrentPosition?.call();
    return (lat: 16.01, lng: 108.02);
  }
}

class _PassThroughCompressor implements ImageCompressorPort {
  @override
  Future<Uint8List> compressToJpeg(
    Uint8List input, {
    required int quality,
    int? maxWidth,
    int? maxHeight,
  }) async =>
      input;
}

class _ResolutionAwareCompressor implements ImageCompressorPort {
  final List<({int quality, int? maxWidth, int? maxHeight})> calls = [];

  @override
  Future<Uint8List> compressToJpeg(
    Uint8List input, {
    required int quality,
    int? maxWidth,
    int? maxHeight,
  }) async {
    calls.add((quality: quality, maxWidth: maxWidth, maxHeight: maxHeight));
    // Stay over 2 MB even at lowest quality until resolution is reduced <= 960.
    if ((maxWidth ?? 1920) > 960) {
      return Uint8List(CapturedImage.maxBytes + 1024);
    }
    return Uint8List(1024);
  }
}

class _FixedClock implements CaptureClock {
  _FixedClock(this._now);

  DateTime _now;

  void advance(Duration delta) {
    _now = _now.add(delta);
  }

  @override
  DateTime now() => _now;
}

void main() {
  test('fitWithinMax keeps both edges inside the max box', () {
    // Regression: plugin min(scaleW, scaleH) would yield 2560×1920 for this input.
    final fitted = fitWithinMax(
      srcWidth: 4000,
      srcHeight: 3000,
      maxWidth: 1920,
      maxHeight: 1920,
    );
    expect(fitted.width, 1920);
    expect(fitted.height, 1440);
  });

  test('fitWithinMax does not upscale small images', () {
    final fitted = fitWithinMax(
      srcWidth: 800,
      srcHeight: 600,
      maxWidth: 1920,
      maxHeight: 1920,
    );
    expect(fitted.width, 800);
    expect(fitted.height, 600);
  });

  test('FlutterImageCompressorPort passes fitted minWidth/minHeight to plugin', () async {
    var sawMinWidth = 0;
    var sawMinHeight = 0;
    final port = FlutterImageCompressorPort(
      decodeSize: (_) async => (width: 4000, height: 3000),
      compress: (
        input, {
        required minWidth,
        required minHeight,
        required quality,
      }) async {
        sawMinWidth = minWidth;
        sawMinHeight = minHeight;
        return Uint8List(64);
      },
    );

    await port.compressToJpeg(
      Uint8List(16),
      quality: 85,
      maxWidth: 1920,
      maxHeight: 1920,
    );

    expect(sawMinWidth, 1920);
    expect(sawMinHeight, 1440);
  });

  test('cameraPermissionMessage explains denied camera access', () {
    expect(
      cameraPermissionMessage(
        CameraException('CameraAccessDenied', 'denied'),
      ),
      contains('quyền camera'),
    );
  });

  test('FlutterCameraCapturePort without controller refuses headless capture', () async {
    await expectLater(
      const FlutterCameraCapturePort().takePicture(),
      throwsA(
        isA<StateError>().having(
          (e) => e.message,
          'message',
          contains('xem trước'),
        ),
      ),
    );
  });

  test('capture takes photo in-app, stamps time before GPS wait, and stays under 2 MB', () async {
    final temp = await Directory.systemTemp.createTemp('wrms_cap_');
    addTearDown(() async {
      if (await temp.exists()) {
        await temp.delete(recursive: true);
      }
    });
    final captureTime = DateTime.utc(2026, 6, 1, 12, 0, 0);
    final clock = _FixedClock(captureTime);
    final events = <String>[];

    final service = CaptureService(
      camera: _FakeCamera(
        Uint8List.fromList(List<int>.filled(1024, 7)),
        onTakePicture: () => events.add('camera'),
      ),
      location: _FixedLocation(
        onCurrentPosition: () async {
          events.add('gps');
          clock.advance(const Duration(seconds: 25));
        },
      ),
      compressor: _PassThroughCompressor(),
      clock: clock,
      temporaryDirectory: () async => temp,
    );

    final result = await service.capture();

    expect(events, ['camera', 'gps']);
    expect(result.lat, 16.01);
    expect(result.lng, 108.02);
    expect(result.capturedAt, captureTime);
    expect(result.byteLength, lessThanOrEqualTo(CapturedImage.maxBytes));
    expect(await result.file.exists(), isTrue);
  });

  test('capture reduces resolution when quality reduction alone exceeds 2 MB', () async {
    final temp = await Directory.systemTemp.createTemp('wrms_cap_res_');
    addTearDown(() async {
      if (await temp.exists()) {
        await temp.delete(recursive: true);
      }
    });
    final compressor = _ResolutionAwareCompressor();
    final service = CaptureService(
      camera: _FakeCamera(Uint8List(CapturedImage.maxBytes + 4096)),
      location: _FixedLocation(),
      compressor: compressor,
      clock: _FixedClock(DateTime.utc(2026, 6, 1, 12, 0, 0)),
      temporaryDirectory: () async => temp,
    );

    final result = await service.capture();

    expect(result.byteLength, lessThanOrEqualTo(CapturedImage.maxBytes));
    expect(compressor.calls.any((c) => (c.maxWidth ?? 1920) <= 960), isTrue);
  });
}
