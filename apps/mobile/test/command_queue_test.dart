import 'dart:io';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/queue/command_queue.dart';
import 'package:wrms/shell/session/memory_session_store.dart';

void main() {
  late Directory tempDir;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('wrms_queue_');
  });

  tearDown(() async {
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  test('network failure keeps command and retry reuses Idempotency-Key', () async {
    final store = MemorySessionStore();
    await store.writeToken('t');
    final keys = <String?>[];
    var failOnce = true;

    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _CallbackAdapter((options) async {
      keys.add(options.headers['Idempotency-Key']?.toString());
      if (failOnce) {
        failOnce = false;
        throw DioException(
          requestOptions: options,
          type: DioExceptionType.connectionError,
          error: const SocketException('offline'),
        );
      }
      return ResponseBody.fromString(
        '{}',
        200,
        headers: {
          Headers.contentTypeHeader: [Headers.jsonContentType],
        },
      );
    });

    final queue = CommandQueue(
      dio: dio,
      sessionStore: store,
      storageDir: tempDir,
    );

    try {
      await queue.sendOrEnqueue(
        method: 'POST',
        path: '/api/v1/assignee/tasks/1/evidence',
        idempotencyKey: 'same-key-1',
        body: {'note': 'ok'},
      );
      fail('expected network error');
    } on DioException {
      // expected
    }

    final pending = await queue.list();
    expect(pending, hasLength(1));
    expect(pending.single.idempotencyKey, 'same-key-1');

    await queue.retry(pending.single.id);
    expect(await queue.list(), isEmpty);
    expect(keys, ['same-key-1', 'same-key-1']);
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
