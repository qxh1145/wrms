import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/auth/auth_copy.dart';
import 'package:wrms/auth/auth_session.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_service.dart';
import 'package:wrms/shell/session/memory_session_store.dart';

class _ScriptedAdapter implements HttpClientAdapter {
  _ScriptedAdapter(this.handlers);

  final List<ResponseBody Function(RequestOptions options)> handlers;
  int index = 0;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    if (index >= handlers.length) {
      return ResponseBody.fromString('unexpected', 500);
    }
    return handlers[index++](options);
  }
}

AuthSession _buildSession({
  required MemorySessionStore store,
  required Dio dio,
  FakeDeviceTokenRegistrar? registrar,
  FakePushTokenSource? tokenSource,
}) {
  final api = ShellApi(
    baseUrl: 'http://example.test',
    sessionStore: store,
    forceUpdate: ForceUpdateController(),
    dio: dio,
  );
  final push = PushService(
    tokenSource: tokenSource ?? FakePushTokenSource('fake-fcm'),
    registrar: registrar ?? FakeDeviceTokenRegistrar(),
    router: NotificationRouter(),
  );
  return AuthSession(
    sessionStore: store,
    api: api,
    pushService: push,
  );
}

void main() {
  test('bootstrap without token goes to login', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([]);
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();

    expect(session.status, AuthStatus.unauthenticated);
  });

  test('bootstrap with mustChangePassword opens Mobile-2 without FCM sync',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final registrar = FakeDeviceTokenRegistrar();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'id': '11111111-1111-1111-1111-111111111111',
              'username': 'a',
              'fullName': 'A',
              'role': 'TASK_ASSIGNEE',
              'mustChangePassword': true,
            }),
            200,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
    );

    await session.bootstrap();

    expect(session.status, AuthStatus.mustChangePassword);
    expect(registrar.registeredTokens, isEmpty);
  });

  test('bootstrap treats 403 PASSWORD_CHANGE_REQUIRED as Mobile-2', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'code': 'PASSWORD_CHANGE_REQUIRED',
              'message': 'need change',
            }),
            403,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();

    expect(session.status, AuthStatus.mustChangePassword);
    expect(await store.readToken(), 'tok');
  });

  test('login with mustChangePassword opens Mobile-2 without FCM sync', () async {
    final store = MemorySessionStore();
    final registrar = FakeDeviceTokenRegistrar();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'id': '11111111-1111-1111-1111-111111111111',
              'username': 'assignee',
              'fullName': 'A',
              'role': 'TASK_ASSIGNEE',
              'mustChangePassword': true,
              'token': 'session-tok',
            }),
            200,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
      tokenSource: FakePushTokenSource('fcm-1'),
    );
    await session.bootstrap();

    final error = await session.login(username: 'assignee', password: 'secret');

    expect(error, isNull);
    expect(session.status, AuthStatus.mustChangePassword);
    expect(await store.readToken(), 'session-tok');
    expect(registrar.registeredTokens, isEmpty);
  });

  test('changePassword enters shell and syncs FCM', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final registrar = FakeDeviceTokenRegistrar();
    final adapter = _ScriptedAdapter([
      (options) {
        expect(options.path, contains('/me/password'));
        return ResponseBody.fromString('', 204);
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
      tokenSource: FakePushTokenSource('fcm-after'),
    );
    // Simulate Mobile-2 without going through bootstrap GET /me.
    expect(
      await session.changePassword(
        currentPassword: 'old-secret',
        newPassword: 'new-secret1',
      ),
      isNull,
    );
    expect(session.status, AuthStatus.authenticated);
    expect(registrar.registeredTokens, ['fcm-after']);
  });

  test('login stores token and syncs FCM after password gate', () async {
    final store = MemorySessionStore();
    final registrar = FakeDeviceTokenRegistrar();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'id': '11111111-1111-1111-1111-111111111111',
              'username': 'assignee',
              'fullName': 'A',
              'role': 'TASK_ASSIGNEE',
              'mustChangePassword': false,
              'token': 'session-tok',
            }),
            200,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
      tokenSource: FakePushTokenSource('fcm-1'),
    );

    final error = await session.login(username: 'assignee', password: 'secret');

    expect(error, isNull);
    expect(session.status, AuthStatus.authenticated);
    expect(await store.readToken(), 'session-tok');
    expect(registrar.registeredTokens, ['fcm-1']);
  });

  test('logout network failure keeps local session', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _ScriptedAdapter([
      (_) => throw DioException(
            requestOptions: RequestOptions(path: '/api/v1/auth/logout'),
            type: DioExceptionType.connectionError,
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);
    session.debugMarkAuthenticated();

    final error = await session.logout();

    expect(error, AuthCopy.offlineAction);
    expect(await store.readToken(), 'tok');
    expect(session.status, AuthStatus.authenticated);
  });

  test('successful logout clears local session and sends device token', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _ScriptedAdapter([
      (options) {
        expect(options.path, contains('/auth/logout'));
        final data = options.data;
        expect(data, isA<Map>());
        expect((data as Map)['deviceToken'], 'fake-fcm');
        return ResponseBody.fromString('', 204);
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);
    await session.pushService.syncTokenAfterSession();
    session.debugMarkAuthenticated();

    final error = await session.logout();

    expect(error, isNull);
    expect(await store.readToken(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('bootstrap network error keeps token', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _ScriptedAdapter([
      (_) => throw DioException(
            requestOptions: RequestOptions(path: '/api/v1/me'),
            type: DioExceptionType.connectionTimeout,
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();

    expect(session.status, AuthStatus.bootstrapNetworkError);
    expect(await store.readToken(), 'tok');
  });

  test('login WRONG_PLATFORM keeps login and shows ApiError message', () async {
    final store = MemorySessionStore();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'code': 'WRONG_PLATFORM',
              'message': 'Tài khoản này dùng trên web.',
            }),
            403,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final error = await session.login(username: 'officer', password: 'secret');

    expect(error, 'Tài khoản này dùng trên web.');
    expect(session.status, AuthStatus.unauthenticated);
    expect(await store.readToken(), isNull);
  });

  test('login LOGIN_LOCKED shows ApiError message', () async {
    final store = MemorySessionStore();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'code': 'LOGIN_LOCKED',
              'message': 'Tạm khóa đăng nhập 15 phút.',
            }),
            429,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final error = await session.login(username: 'locked', password: 'secret');

    expect(error, 'Tạm khóa đăng nhập 15 phút.');
    expect(session.status, AuthStatus.unauthenticated);
    expect(await store.readToken(), isNull);
  });

  test('login ACCOUNT_LOCKED shows ApiError message', () async {
    final store = MemorySessionStore();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode({
              'code': 'ACCOUNT_LOCKED',
              'message': 'Tài khoản đã bị khóa.',
            }),
            403,
            headers: {
              Headers.contentTypeHeader: [Headers.jsonContentType],
            },
          ),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final error = await session.login(username: 'locked', password: 'secret');

    expect(error, 'Tài khoản đã bị khóa.');
    expect(session.status, AuthStatus.unauthenticated);
    expect(await store.readToken(), isNull);
  });

  test('logout without FCM token still clears after success', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _ScriptedAdapter([
      (options) {
        expect(options.path, contains('/auth/logout'));
        final data = options.data;
        expect(data, isA<Map>());
        expect((data as Map).containsKey('deviceToken'), isFalse);
        return ResponseBody.fromString('', 204);
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = adapter;
    final session = _buildSession(
      store: store,
      dio: dio,
      tokenSource: FakePushTokenSource(null),
    );
    session.debugMarkAuthenticated();

    final error = await session.logout();

    expect(error, isNull);
    expect(await store.readToken(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('onUnauthenticated clears local session to login', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([]);
    final session = _buildSession(store: store, dio: dio);
    session.debugMarkAuthenticated();

    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);

    expect(await store.readToken(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });
}
