import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/app_version.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_interceptor.dart';
import 'package:wrms/shell/session/memory_session_store.dart';

class _RecordingAdapter implements HttpClientAdapter {
  Map<String, dynamic>? lastHeaders;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    lastHeaders = Map<String, dynamic>.from(options.headers);
    return ResponseBody.fromString(
      '{"status":"UP"}',
      200,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
}

void main() {
  test('interceptor adds Bearer, X-Client and X-App-Version', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok-1');
    final force = ForceUpdateController();
    final adapter = _RecordingAdapter();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    dio.interceptors.add(
      ShellInterceptor(sessionStore: store, forceUpdate: force),
    );

    await dio.get<void>('/api/v1/health');

    expect(adapter.lastHeaders?['Authorization'], 'Bearer tok-1');
    expect(adapter.lastHeaders?['X-Client'], kClientType);
    expect(adapter.lastHeaders?['X-App-Version'], kAppVersion);
  });

  test('426 APP_VERSION_TOO_OLD blocks the shell', () async {
    final store = MemorySessionStore();
    final force = ForceUpdateController();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ErrorAdapter(426, {
      'code': 'APP_VERSION_TOO_OLD',
      'message': 'Phiên bản ứng dụng đã cũ. Vui lòng cập nhật.',
    });
    dio.interceptors.add(
      ShellInterceptor(sessionStore: store, forceUpdate: force),
    );

    try {
      await dio.get<void>('/api/v1/me');
      fail('expected DioException');
    } on DioException {
      // expected
    }

    expect(force.isBlocked, isTrue);
    expect(force.message, contains('cũ'));
  });
}

class _ErrorAdapter implements HttpClientAdapter {
  _ErrorAdapter(this.statusCode, this.body);

  final int statusCode;
  final Map<String, dynamic> body;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    return ResponseBody.fromString(
      '{"code":"${body['code']}","message":"${body['message']}"}',
      statusCode,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
}
