import 'dart:io';

import 'package:dio/dio.dart';
import 'package:uuid/uuid.dart';

import '../http/shell_headers.dart';
import '../session/session_store.dart';

/// Hand-written multipart upload (AD-1 Conventions: vỏ tự viết `/uploads`).
///
/// One file per request. Returns `uploadId` from the JSON body.
/// Backend route itself is Story 0.10 — against a missing server this still
/// shapes the request correctly for tests with a mock adapter.
Future<String> uploadImage({
  required Dio dio,
  required SessionStore sessionStore,
  required File file,
  String? idempotencyKey,
  String source = 'CAMERA',
  DateTime? capturedAt,
  double? lat,
  double? lng,
  String fieldName = 'file',
}) async {
  final token = await sessionStore.readToken();
  final headers = shellHeaders(bearerToken: token);
  headers['Idempotency-Key'] =
      (idempotencyKey != null && idempotencyKey.trim().isNotEmpty)
          ? idempotencyKey
          : const Uuid().v4();

  final form = FormData.fromMap({
    fieldName: await MultipartFile.fromFile(
      file.path,
      filename: file.uri.pathSegments.isNotEmpty
          ? file.uri.pathSegments.last
          : 'image.jpg',
    ),
    'source': source,
    'capturedAt': ?capturedAt?.toUtc().toIso8601String(),
    'lat': ?lat,
    'lng': ?lng,
  });

  final response = await dio.post<Map<String, dynamic>>(
    '/api/v1/uploads',
    data: form,
    options: Options(headers: headers, contentType: 'multipart/form-data'),
  );

  final data = response.data;
  final uploadId = data?['uploadId']?.toString();
  if (uploadId == null || uploadId.isEmpty) {
    throw StateError('POST /uploads response missing uploadId');
  }
  return uploadId;
}
