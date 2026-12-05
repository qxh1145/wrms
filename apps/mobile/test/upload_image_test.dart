import 'dart:io';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/app_version.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/upload/upload_image.dart';

void main() {
  test('uploadImage posts multipart with shell headers and returns uploadId', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final temp = await Directory.systemTemp.createTemp('wrms_up_');
    addTearDown(() async {
      try {
        if (await temp.exists()) {
          await temp.delete(recursive: true);
        }
      } catch (_) {
        // Windows may still hold the multipart handle briefly.
      }
    });
    final file = File('${temp.path}/a.jpg');
    await file.writeAsBytes([1, 2, 3, 4]);

    late RequestOptions seen;
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _CallbackAdapter((options) async {
      seen = options;
      return ResponseBody.fromString(
        '{"uploadId":"up-123"}',
        200,
        headers: {
          Headers.contentTypeHeader: [Headers.jsonContentType],
        },
      );
    });

    final id = await uploadImage(
      dio: dio,
      sessionStore: store,
      file: file,
      source: 'CAMERA',
      capturedAt: DateTime.utc(2026, 1, 2, 3, 4, 5),
      lat: 16.0,
      lng: 108.0,
    );

    expect(id, 'up-123');
    expect(seen.path, '/api/v1/uploads');
    expect(seen.method, 'POST');
    expect(seen.headers['Authorization'], 'Bearer tok');
    expect(seen.headers['X-Client'], kClientType);
    expect(seen.headers['X-App-Version'], kAppVersion);
    expect(seen.data, isA<FormData>());
  });
}

class _CallbackAdapter implements HttpClientAdapter {
  _CallbackAdapter(this._handler);

  final Future<ResponseBody> Function(RequestOptions options) _handler;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) =>
      _handler(options);
}
