import 'dart:io';

/// Result of the shell capture pipeline (A4): file ≤ 2 MB + GPS + timestamp.
class CapturedImage {
  const CapturedImage({
    required this.file,
    required this.capturedAt,
    required this.lat,
    required this.lng,
    required this.byteLength,
  });

  final File file;
  final DateTime capturedAt;
  final double lat;
  final double lng;
  final int byteLength;

  static const maxBytes = 2 * 1024 * 1024;
}
