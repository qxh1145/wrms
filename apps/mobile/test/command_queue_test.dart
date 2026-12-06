import 'dart:async';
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

  test('non-JSON body like FormData is rejected upfront without masking network errors', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final queue = CommandQueue(
      dio: dio,
      sessionStore: store,
      storageDir: tempDir,
    );

    await expectLater(
      queue.enqueue(
        method: 'POST',
        path: '/api/v1/uploads',
        idempotencyKey: 'k-form',
        body: FormData.fromMap({'a': '1'}),
      ),
      throwsArgumentError,
    );

    await expectLater(
      queue.sendOrEnqueue(
        method: 'POST',
        path: '/api/v1/uploads',
        idempotencyKey: 'k-form',
        body: FormData.fromMap({'a': '1'}),
      ),
      throwsArgumentError,
    );
    expect(await queue.list(), isEmpty);
  });

  test('concurrent enqueue and retry preserves newly enqueued commands', () async {
    final store = MemorySessionStore();
    final retryStarted = Completer<void>();
    final allowRetryFinish = Completer<void>();

    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _CallbackAdapter((options) async {
      retryStarted.complete();
      await allowRetryFinish.future;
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

    final first = await queue.enqueue(
      method: 'POST',
      path: '/api/v1/cmd-1',
      idempotencyKey: 'k-1',
      body: {'n': 1},
    );

    final retryFuture = queue.retry(first.id);
    await retryStarted.future;

    await Future.wait([
      queue.enqueue(
        method: 'POST',
        path: '/api/v1/cmd-2',
        idempotencyKey: 'k-2',
        body: {'n': 2},
      ),
      queue.enqueue(
        method: 'POST',
        path: '/api/v1/cmd-3',
        idempotencyKey: 'k-3',
        body: {'n': 3},
      ),
    ]);

    allowRetryFinish.complete();
    await retryFuture;

    final remaining = await queue.list();
    expect(remaining.map((e) => e.idempotencyKey), unorderedEquals(['k-2', 'k-3']));
  });

  test('retry drops business 4xx rejection and supports explicit remove', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _CallbackAdapter((options) async {
      final status = options.path == '/api/v1/invalid-state' ? 409 : 503;
      return ResponseBody.fromString(
        '{"code":"INVALID_STATE","message":"cancelled"}',
        status,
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

    final invalid = await queue.enqueue(
      method: 'POST',
      path: '/api/v1/invalid-state',
      idempotencyKey: 'k-invalid',
    );
    final transient = await queue.enqueue(
      method: 'POST',
      path: '/api/v1/server-busy',
      idempotencyKey: 'k-busy',
    );

    await expectLater(queue.retry(invalid.id), throwsA(isA<DioException>()));
    expect((await queue.list()).map((e) => e.id), [transient.id]);

    await expectLater(queue.retry(transient.id), throwsA(isA<DioException>()));
    expect((await queue.list()).map((e) => e.id), [transient.id]);

    expect(await queue.remove(transient.id), isTrue);
    expect(await queue.remove(transient.id), isFalse);
    expect(await queue.list(), isEmpty);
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
