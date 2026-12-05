import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/capture/capture_service.dart';
import 'package:wrms/shell/capture/captured_image.dart';

class _FixedLocation implements LocationPort {
  @override
  Future<({double lat, double lng})> currentPosition() async =>
      (lat: 16.01, lng: 108.02);
}

class _PassThroughCompressor implements ImageCompressorPort {
  @override
  Future<Uint8List> compressToJpeg(Uint8List input, {required int quality}) async =>
      input;
}

class _FixedClock implements CaptureClock {
  @override
  DateTime now() => DateTime.utc(2026, 6, 1, 12, 0, 0);
}

void main() {
  test('processCapturedBytes attaches GPS, time and stays under 2 MB', () async {
    final temp = await Directory.systemTemp.createTemp('wrms_cap_');
    final service = CaptureService(
      location: _FixedLocation(),
      compressor: _PassThroughCompressor(),
      clock: _FixedClock(),
      temporaryDirectory: () async => temp,
    );

    final bytes = Uint8List.fromList(List<int>.filled(1024, 7));
    final result = await service.processCapturedBytes(bytes);

    expect(result.lat, 16.01);
    expect(result.lng, 108.02);
    expect(result.capturedAt, DateTime.utc(2026, 6, 1, 12, 0, 0));
    expect(result.byteLength, lessThanOrEqualTo(CapturedImage.maxBytes));
    expect(await result.file.exists(), isTrue);

    await temp.delete(recursive: true);
  });
}
