import 'dart:async';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/ui/shell_home_screen.dart';

class _ThrowingConfigSource implements AppConfigSource {
  _ThrowingConfigSource(this.error);

  final Object error;

  @override
  Future<AppConfig> load() async => throw error;
}

class _OkConfigSource implements AppConfigSource {
  @override
  Future<AppConfig> load() async => const AppConfig(
        sourceUrl: 'https://git.example/wrms',
        commit: 'abc1234',
      );
}

class _Config401Adapter implements HttpClientAdapter {
  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    return ResponseBody.fromString(
      '{"code":"UNAUTHORIZED","message":"login required"}',
      401,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
}

void main() {
  testWidgets('About shows snackbar when config load fails', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _ThrowingConfigSource(
            DioException(
              requestOptions: RequestOptions(path: '/api/v1/config'),
              type: DioExceptionType.connectionError,
              message: 'offline',
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Kiểm tra mạng'), findsOneWidget);
    expect(find.text('Giới thiệu'), findsNothing);
  });

  testWidgets('About shows login message on 401 without opening screen', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _ThrowingConfigSource(
            DioException(
              requestOptions: RequestOptions(path: '/api/v1/config'),
              response: Response(
                requestOptions: RequestOptions(path: '/api/v1/config'),
                statusCode: 401,
              ),
              type: DioExceptionType.badResponse,
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.textContaining('đăng nhập'), findsOneWidget);
  });

  testWidgets('About opens when config loads', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(configSource: _OkConfigSource()),
      ),
    );

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.text('Mã nguồn (AGPL-3.0)'), findsOneWidget);
    expect(find.text('abc1234'), findsOneWidget);
  });

  test('GET /config with skipUnauthenticated does not clear session on 401', () async {
    final store = MemorySessionStore();
    await store.writeToken('keep-me');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _Config401Adapter();
    final api = ShellApi(
      baseUrl: 'http://example.test',
      sessionStore: store,
      forceUpdate: ForceUpdateController(),
      onUnauthenticated: () => unawaited(store.clear()),
      dio: dio,
    );

    await expectLater(
      api.dio.get<void>(
        '/api/v1/config',
        options: Options(extra: const {'skipUnauthenticated': true}),
      ),
      throwsA(isA<DioException>()),
    );
    expect(await store.readToken(), 'keep-me');

    await expectLater(
      api.dio.get<void>('/api/v1/me'),
      throwsA(isA<DioException>()),
    );
    await pumpEventQueue();
    expect(await store.readToken(), isNull);
  });
}
