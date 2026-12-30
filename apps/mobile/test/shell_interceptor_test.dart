import 'dart:async';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:package_info_plus/package_info_plus.dart';
import 'package:wrms/shell/app_version.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_interceptor.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';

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
  setUp(() async {
    TestWidgetsFlutterBinding.ensureInitialized();
    PackageInfo.setMockInitialValues(
      appName: 'wrms',
      packageName: 'com.cfrms.wrms',
      version: '1.0.0',
      buildNumber: '1',
      buildSignature: '',
    );
    setAppVersionForTest(null);
    await loadAppVersion();
  });

  tearDown(() {
    setAppVersionForTest(null);
  });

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
    expect(adapter.lastHeaders?['X-App-Version'], appVersion);
    expect(adapter.lastHeaders?['X-App-Version'], '1.0.0');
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

  test('ShellScope defaults configSource to /api/v1/config and wires 401 onUnauthenticated', () async {
    final store = MemorySessionStore();
    await store.writeToken('stale-token');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ConfigAnd401Adapter();

    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: store,
      dio: dio,
      onUnauthenticated: () => unawaited(store.clear()),
    );

    expect(scope.configSource, isA<HttpAppConfigSource>());
    expect(scope.deviceTokenRegistrar, isA<FakeDeviceTokenRegistrar>());
    expect(scope.deviceTokenRegistrar.registersWithBackend, isFalse);
    final config = await scope.configSource.load();
    expect(config.sourceUrl, 'https://git.cfrms.test/wrms');
    expect(config.commit, 'abcdef12');

    await expectLater(
      scope.dio.get<void>('/api/v1/me'),
      throwsA(isA<DioException>()),
    );
    expect(await store.readToken(), isNull);
  });

  test('ShellScope useRealFcm wires Firebase token source with HTTP registrar', () {
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: MemorySessionStore(),
      useRealFcm: true,
    );

    expect(scope.deviceTokenRegistrar, isA<HttpDeviceTokenRegistrar>());
    expect(scope.deviceTokenRegistrar.registersWithBackend, isTrue);
  });
}

class _ConfigAnd401Adapter implements HttpClientAdapter {
  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    if (options.path == '/api/v1/config') {
      return ResponseBody.fromString(
        '{"sourceUrl":"https://git.cfrms.test/wrms","commit":"abcdef12"}',
        200,
        headers: {
          Headers.contentTypeHeader: [Headers.jsonContentType],
        },
      );
    }
    return ResponseBody.fromString(
      '{"code":"UNAUTHENTICATED","message":"Phiên hết hạn."}',
      401,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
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
