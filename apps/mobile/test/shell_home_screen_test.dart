import 'dart:async';
import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:wrms/auth/auth_copy.dart';
import 'package:wrms/auth/auth_session.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_service.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';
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
    if (options.path.contains('/config')) {
      return ResponseBody.fromString(
        '{"code":"UNAUTHORIZED","message":"login required"}',
        401,
        headers: {
          Headers.contentTypeHeader: [Headers.jsonContentType],
        },
      );
    }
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
  testWidgets('hides About button when there is no session', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: MemorySessionStore(),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.byTooltip('Giới thiệu'), findsNothing);
  });

  testWidgets('shows About when session exists and opens config values', (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');

    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: store,
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.byTooltip('Giới thiệu'), findsOneWidget);
    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.text('Mã nguồn (AGPL-3.0)'), findsOneWidget);
    expect(find.text('abc1234'), findsOneWidget);
  });

  testWidgets('hides About button again after session is cleared', (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');

    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: store,
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.byTooltip('Giới thiệu'), findsOneWidget);

    await store.clear();
    await tester.pumpAndSettle();
    expect(find.byTooltip('Giới thiệu'), findsNothing);
  });

  testWidgets('About shows snackbar when config load fails offline', (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');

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
          sessionStore: store,
        ),
      ),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Kiểm tra mạng'), findsOneWidget);
    expect(find.text('Mã nguồn (AGPL-3.0)'), findsNothing);
  });

  testWidgets('About shows session message on 401 without opening screen', (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');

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
          sessionStore: store,
        ),
      ),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.byTooltip('Giới thiệu'));
    await tester.pumpAndSettle();

    expect(find.textContaining('thông tin phiên'), findsOneWidget);
    expect(find.text('Mã nguồn (AGPL-3.0)'), findsNothing);
  });

  test(
    'ShellScope default /config (main path) keeps token on 401; other APIs still clear',
    () async {
      final store = MemorySessionStore();
      await store.writeToken('keep-me');
      final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
      dio.httpClientAdapter = _Config401Adapter();

      // Same wiring as main.dart after the override was removed: no custom configSource.
      final scope = ShellScope.create(
        baseUrl: 'http://example.test',
        sessionStore: store,
        dio: dio,
        onUnauthenticated: () => unawaited(store.clear()),
      );

      expect(scope.configSource, isA<HttpAppConfigSource>());

      await expectLater(
        scope.configSource.load(),
        throwsA(isA<DioException>()),
      );
      expect(await store.readToken(), 'keep-me');

      await expectLater(
        scope.dio.get<void>('/api/v1/me'),
        throwsA(isA<DioException>()),
      );
      await pumpEventQueue();
      expect(await store.readToken(), isNull);
    },
  );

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

  testWidgets('switches cleanly across the 4 NavigationBar tabs', (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');

    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: store,
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.text('Cần xử lý'), findsWidgets);
    expect(find.text('Nhiệm vụ'), findsOneWidget);
    expect(find.text('Thông báo'), findsOneWidget);
    expect(find.text('Hồ sơ'), findsOneWidget);

    await tester.tap(find.text('Nhiệm vụ'));
    await tester.pumpAndSettle();
    expect(find.text('Nhiệm vụ'), findsWidgets);

    await tester.tap(find.text('Thông báo'));
    await tester.pumpAndSettle();
    expect(find.text('Thông báo'), findsWidgets);

    await tester.tap(find.text('Hồ sơ'));
    await tester.pumpAndSettle();
    expect(find.text('Chưa đăng nhập.'), findsOneWidget);
  });

  testWidgets('preserves unsaved ProfileScreen edits across tab switches and clamps initialIndex',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = _ProfileAdapter([
        (_) => _jsonBody({
              'id': '11111111-1111-1111-1111-111111111111',
              'username': 'cb.ktht',
              'fullName': 'Tên Ban Đầu',
              'role': 'TASK_ASSIGNEE',
              'mustChangePassword': false,
              'unitId': null,
              'unitCode': null,
              'unitName': null,
              'position': null,
              'yearOfBirth': null,
              'phone': null,
              'email': null,
              'avatarUrl': null,
              'registeredAt': null,
            }),
        (_) => _jsonBody({
              'id': '11111111-1111-1111-1111-111111111111',
              'username': 'cb.ktht',
              'fullName': 'Tên Ban Đầu',
              'role': 'TASK_ASSIGNEE',
              'mustChangePassword': false,
              'unitId': null,
              'unitCode': null,
              'unitName': null,
              'position': null,
              'yearOfBirth': null,
              'phone': null,
              'email': null,
              'avatarUrl': null,
              'registeredAt': null,
            }),
      ]);
    final auth = AuthSession(
      sessionStore: store,
      api: ShellApi(
        baseUrl: 'http://example.test',
        sessionStore: store,
        forceUpdate: ForceUpdateController(),
        dio: dio,
      ),
      pushService: PushService(
        tokenSource: FakePushTokenSource(null),
        registrar: FakeDeviceTokenRegistrar(),
        router: NotificationRouter(),
      ),
    )..debugMarkAuthenticated(
        me: MeProfile.fromJson({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Tên Ban Đầu',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': null,
          'phone': null,
          'email': null,
          'avatarUrl': null,
          'registeredAt': null,
        }),
      );

    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: store,
          authSession: auth,
          initialIndex: 99,
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('cb.ktht'), findsOneWidget);
    await tester.enterText(find.byType(TextField).at(0), 'Chưa Lưu');
    await tester.tap(find.text('Nhiệm vụ'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Hồ sơ'));
    await tester.pumpAndSettle();
    expect(find.text('Chưa Lưu'), findsOneWidget);
  });

  testWidgets('opening Profile tab refreshes GET /me and saves only edited fields',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('session-token');
    var getCalls = 0;
    Map<String, dynamic>? patchBody;
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = _ProfileAdapter([
        (options) {
          getCalls++;
          expect(options.method, 'GET');
          expect(options.path, '/api/v1/me');
          return _jsonBody({
            'id': '11111111-1111-1111-1111-111111111111',
            'username': 'cb.ktht',
            'fullName': 'Tên Ban Đầu',
            'role': 'TASK_ASSIGNEE',
            'mustChangePassword': false,
            'unitId': null,
            'unitCode': null,
            'unitName': null,
            'position': null,
            'yearOfBirth': 1990,
            'phone': '0909999999',
            'email': 'web@hoaxuan.gov.vn',
            'avatarUrl': null,
            'registeredAt': null,
          });
        },
        (options) {
          expect(options.method, 'PATCH');
          expect(options.path, '/api/v1/me');
          patchBody = Map<String, dynamic>.from(options.data as Map);
          return _jsonBody({
            'id': '11111111-1111-1111-1111-111111111111',
            'username': 'cb.ktht',
            'fullName': 'Tên Đã Sửa',
            'role': 'TASK_ASSIGNEE',
            'mustChangePassword': false,
            'unitId': null,
            'unitCode': null,
            'unitName': null,
            'position': null,
            'yearOfBirth': 1990,
            'phone': '0909999999',
            'email': 'web@hoaxuan.gov.vn',
            'avatarUrl': null,
            'registeredAt': null,
          });
        },
      ]);
    final auth = AuthSession(
      sessionStore: store,
      api: ShellApi(
        baseUrl: 'http://example.test',
        sessionStore: store,
        forceUpdate: ForceUpdateController(),
        dio: dio,
      ),
      pushService: PushService(
        tokenSource: FakePushTokenSource(null),
        registrar: FakeDeviceTokenRegistrar(),
        router: NotificationRouter(),
      ),
    )..debugMarkAuthenticated(
        me: MeProfile.fromJson({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Tên Ban Đầu',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': 1990,
          'phone': '0901111111',
          'email': 'old@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }),
      );

    await tester.pumpWidget(
      MaterialApp(
        home: ShellHomeScreen(
          configSource: _OkConfigSource(),
          sessionStore: store,
          authSession: auth,
          initialIndex: 0,
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(getCalls, 0);

    await tester.tap(find.text('Hồ sơ'));
    await tester.pumpAndSettle();
    expect(getCalls, 1);
    expect(find.text('0909999999'), findsOneWidget);

    await tester.enterText(find.byType(TextField).at(0), 'Tên Đã Sửa');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();

    expect(patchBody, {'fullName': 'Tên Đã Sửa'});
    expect(auth.me?.phone, '0909999999');
  });
}

ResponseBody _jsonBody(Map<String, dynamic> body) => ResponseBody.fromString(
      jsonEncode(body),
      200,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );

class _ProfileAdapter implements HttpClientAdapter {
  _ProfileAdapter(this.handlers);

  final List<ResponseBody Function(RequestOptions)> handlers;
  int calls = 0;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    return handlers[calls++](options);
  }
}
