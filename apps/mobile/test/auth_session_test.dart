import 'dart:async';
import 'dart:convert';
import 'dart:io';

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
import 'package:wrms/shell/session/session_store.dart';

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

Map<String, dynamic> _loginBody({required bool mustChangePassword}) => {
      'token': 'session-tok',
      'user': {
        'id': '11111111-1111-1111-1111-111111111111',
        'username': 'assignee',
        'fullName': 'A',
        'role': 'TASK_ASSIGNEE',
        'mustChangePassword': mustChangePassword,
        'unitId': null,
        'unitCode': null,
        'unitName': null,
        'position': null,
        'yearOfBirth': null,
        'phone': null,
        'email': null,
        'avatarUrl': null,
        'registeredAt': null,
      },
    };

ResponseBody _json(Object body, int status) => ResponseBody.fromString(
      jsonEncode(body),
      status,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );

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
            jsonEncode(_loginBody(mustChangePassword: true)),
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

    final error = await session.login(username: 'assignee', password: 'test-only-pass');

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
        currentPassword: 'test-only-old',
        newPassword: 'test-only-new1',
      ),
      isNull,
    );
    expect(session.status, AuthStatus.authenticated);
    expect(registrar.registeredTokens, ['fcm-after']);
  });

  test('changePassword maps server field errors per field', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({
            'code': 'VALIDATION_FAILED',
            'message': 'Dữ liệu không hợp lệ.',
            'fields': [
              {
                'field': 'currentPassword',
                'message': 'Mật khẩu hiện tại không đúng.',
              },
            ],
          }, 400),
    ]);
    final session = _buildSession(store: store, dio: dio);

    final failure = await session.changePassword(
      currentPassword: 'test-only-old',
      newPassword: 'test-only-new1',
    );

    expect(failure, isNotNull);
    expect(failure!.fieldErrors, {
      'currentPassword': 'Mật khẩu hiện tại không đúng.',
    });
    expect(failure.message, isNull);
    expect(session.status, isNot(AuthStatus.authenticated));
  });

  test('login stores token and syncs FCM after password gate', () async {
    final store = MemorySessionStore();
    final registrar = FakeDeviceTokenRegistrar();
    final adapter = _ScriptedAdapter([
      (_) => ResponseBody.fromString(
            jsonEncode(_loginBody(mustChangePassword: false)),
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

    final error = await session.login(username: 'assignee', password: 'test-only-pass');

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
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: FakeDeviceTokenRegistrar(registersWithBackend: true),
    );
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

    expect(session.status, AuthStatus.bootstrapFailed);
    expect(session.bootstrapError, AuthCopy.bootstrapNetworkError);
    expect(await store.readToken(), 'tok');
  });

  test('bootstrap 5xx keeps token without network copy', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({'code': 'INTERNAL_ERROR', 'message': 'boom'}, 500),
    ]);
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();

    expect(session.status, AuthStatus.bootstrapFailed);
    expect(session.bootstrapError, AuthCopy.bootstrapFailed);
    expect(await store.readToken(), 'tok');
  });

  test('bootstrap malformed /me body is not reported as offline', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({'unexpected': true}, 200),
    ]);
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();

    expect(session.status, AuthStatus.bootstrapFailed);
    expect(session.bootstrapError, AuthCopy.bootstrapFailed);
    expect(await store.readToken(), 'tok');
  });

  test('logout 5xx still clears local session (best-effort)', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({'code': 'INTERNAL_ERROR', 'message': 'boom'}, 500),
    ]);
    final session = _buildSession(store: store, dio: dio);
    session.debugMarkAuthenticated();

    final error = await session.logout();

    expect(error, isNull);
    expect(await store.readToken(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('logout non-network Dio failure clears local session', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => throw DioException(
            requestOptions: RequestOptions(path: '/api/v1/auth/logout'),
            type: DioExceptionType.unknown,
            error: const FormatException('bad payload'),
          ),
    ]);
    final session = _buildSession(store: store, dio: dio);
    session.debugMarkAuthenticated();

    final error = await session.logout();

    expect(error, isNull);
    expect(await store.readToken(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('logout never sends placeholder FCM token kept only locally', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (options) {
        expect((options.data as Map).containsKey('deviceToken'), isFalse);
        return ResponseBody.fromString('', 204);
      },
    ]);
    final session = _buildSession(store: store, dio: dio);
    await session.pushService.syncTokenAfterSession();
    session.debugMarkAuthenticated();

    expect(await session.logout(), isNull);
    expect(session.status, AuthStatus.unauthenticated);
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

    final error = await session.login(username: 'officer', password: 'test-only-pass');

    expect(error?.message, 'Tài khoản này dùng trên web.');
    expect(error?.invalidFields, isEmpty);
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

    final error = await session.login(username: 'locked', password: 'test-only-pass');

    expect(error?.message, 'Tạm khóa đăng nhập 15 phút.');
    expect(error?.invalidFields, isEmpty);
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

    final error = await session.login(username: 'locked', password: 'test-only-pass');

    expect(error?.message, 'Tài khoản đã bị khóa.');
    expect(error?.invalidFields, isEmpty);
    expect(session.status, AuthStatus.unauthenticated);
    expect(await store.readToken(), isNull);
  });

  test('login 401 invalid credentials marks both fields', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({
            'code': 'UNAUTHENTICATED',
            'message': 'Tên đăng nhập hoặc mật khẩu không đúng.',
          }, 401),
    ]);
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final failure =
        await session.login(username: 'assignee', password: 'test-only-pass');

    expect(failure?.message, 'Tên đăng nhập hoặc mật khẩu không đúng.');
    expect(failure?.invalidFields, {LoginField.username, LoginField.password});
  });

  test('login 5xx shows message without marking fields', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({'code': 'INTERNAL_ERROR', 'message': 'Lỗi hệ thống.'}, 500),
    ]);
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final failure =
        await session.login(username: 'assignee', password: 'test-only-pass');

    expect(failure?.message, 'Lỗi hệ thống.');
    expect(failure?.invalidFields, isEmpty);
    expect(await store.readToken(), isNull);
  });

  test('login offline does not mark any field', () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => throw DioException(
            requestOptions: RequestOptions(path: '/api/v1/auth/login'),
            type: DioExceptionType.connectionError,
          ),
    ]);
    final session = _buildSession(store: store, dio: dio);
    await session.bootstrap();

    final failure =
        await session.login(username: 'assignee', password: 'test-only-pass');

    expect(failure?.message, AuthCopy.offlineAction);
    expect(failure?.invalidFields, isEmpty);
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

  test('successful logout keeps FCM token and stops refresh registration',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final source = FakePushTokenSource('fcm-1');
    final registrar = FakeDeviceTokenRegistrar(registersWithBackend: true);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (options) {
        expect((options.data as Map)['deviceToken'], 'fcm-1');
        return ResponseBody.fromString('', 204);
      },
    ]);
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
      tokenSource: source,
    );
    await session.pushService.syncTokenAfterSession();
    session.debugMarkAuthenticated();

    expect(await session.logout(), isNull);
    source.emitRefresh('fcm-2');
    await Future<void>.delayed(Duration.zero);

    expect(source.deleteCount, 0);
    expect(registrar.registeredTokens, ['fcm-1']);
    expect(session.pushService.backendRegisteredToken, isNull);
  });

  test('logout 5xx deletes FCM token since server may still link it', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final source = FakePushTokenSource('fcm-1');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({'code': 'INTERNAL_ERROR', 'message': 'boom'}, 500),
    ]);
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: FakeDeviceTokenRegistrar(registersWithBackend: true),
      tokenSource: source,
    );
    await session.pushService.syncTokenAfterSession();
    session.debugMarkAuthenticated();

    expect(await session.logout(), isNull);

    expect(source.deleteCount, 1);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('onUnauthenticated deletes FCM token registered with backend', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final source = FakePushTokenSource('fcm-1');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([]);
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: FakeDeviceTokenRegistrar(registersWithBackend: true),
      tokenSource: source,
    );
    await session.pushService.syncTokenAfterSession();
    session.debugMarkAuthenticated();

    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);

    expect(await store.readToken(), isNull);
    expect(source.deleteCount, 1);
    expect(session.pushService.backendRegisteredToken, isNull);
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

  test('bootstrap caches extended MeProfile fields and voluntary changePassword skips FCM sync',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final registrar = FakeDeviceTokenRegistrar();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({
            'id': '11111111-1111-1111-1111-111111111111',
            'username': 'cb.ktht',
            'fullName': 'Nguyễn Văn Cũ',
            'role': 'TASK_ASSIGNEE',
            'mustChangePassword': false,
            'unitId': '22222222-2222-2222-2222-222222222222',
            'unitCode': 'KTHTDT',
            'unitName': 'Phòng KTHTDT',
            'position': 'Chuyên viên',
            'yearOfBirth': 1990,
            'phone': '0901234567',
            'email': 'cb@hoaxuan.gov.vn',
            'avatarUrl': '/api/v1/files/a1?sig=1',
            'registeredAt': null,
          }, 200),
      (options) {
        expect(options.path, '/api/v1/me/password');
        return ResponseBody.fromString('', 204);
      },
      (options) {
        expect(options.method, 'PATCH');
        expect(options.path, '/api/v1/me');
        expect(options.data, {
          'fullName': 'Nguyễn Văn Mới',
          'yearOfBirth': 1991,
          'phone': null,
          'email': 'moi@hoaxuan.gov.vn',
        });
        return _json({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Nguyễn Văn Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': '22222222-2222-2222-2222-222222222222',
          'unitCode': 'KTHTDT',
          'unitName': 'Phòng KTHTDT',
          'position': 'Chuyên viên',
          'yearOfBirth': 1991,
          'phone': null,
          'email': 'moi@hoaxuan.gov.vn',
          'avatarUrl': '/api/v1/files/a1?sig=1',
          'registeredAt': null,
        }, 200);
      },
      (options) {
        expect(options.method, 'DELETE');
        expect(options.path, '/api/v1/me/avatar');
        return _json({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Nguyễn Văn Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': '22222222-2222-2222-2222-222222222222',
          'unitCode': 'KTHTDT',
          'unitName': 'Phòng KTHTDT',
          'position': 'Chuyên viên',
          'yearOfBirth': 1991,
          'phone': null,
          'email': 'moi@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
    ]);
    final session = _buildSession(
      store: store,
      dio: dio,
      registrar: registrar,
      tokenSource: FakePushTokenSource('fcm-1'),
    );

    await session.bootstrap();
    expect(session.me?.unitName, 'Phòng KTHTDT');
    expect(session.me?.position, 'Chuyên viên');
    expect(registrar.registeredTokens, ['fcm-1']);

    final pwFailure = await session.changePassword(
      currentPassword: 'test-only-old',
      newPassword: 'test-only-new1',
      isVoluntary: true,
    );
    expect(pwFailure, isNull);
    expect(session.status, AuthStatus.authenticated);
    expect(registrar.registeredTokens, ['fcm-1']);

    final updateFailure = await session.updateProfile(
      includeFullName: true,
      fullName: 'Nguyễn Văn Mới',
      includeYearOfBirth: true,
      yearOfBirth: 1991,
      includePhone: true,
      phone: null,
      includeEmail: true,
      email: 'moi@hoaxuan.gov.vn',
    );
    expect(updateFailure, isNull);
    expect(session.me?.fullName, 'Nguyễn Văn Mới');
    expect(session.me?.phone, isNull);

    final deleteFailure = await session.deleteAvatar();
    expect(deleteFailure, isNull);
    expect(session.me?.avatarUrl, isNull);
  });

  test('login caches MeProfile, refreshProfile updates, uploadAvatar sends multipart file, and logout invalidates in-flight responses',
      () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final loginPayload = _loginBody(mustChangePassword: false);
    (loginPayload['user'] as Map<String, dynamic>)['position'] = 'Tổ trưởng';
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json(loginPayload, 200),
      (_) => _json({
            'id': '11111111-1111-1111-1111-111111111111',
            'username': 'assignee',
            'fullName': 'Refreshed Name',
            'role': 'TASK_ASSIGNEE',
            'mustChangePassword': false,
            'unitId': null,
            'unitCode': null,
            'unitName': null,
            'position': 'Tổ trưởng',
            'yearOfBirth': null,
            'phone': null,
            'email': null,
            'avatarUrl': null,
            'registeredAt': null,
          }, 200),
      (options) {
        expect(options.method, 'POST');
        expect(options.path, '/api/v1/me/avatar');
        expect(options.data, isA<FormData>());
        return _json({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'assignee',
          'fullName': 'Refreshed Name',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': null,
          'phone': null,
          'email': null,
          'avatarUrl': '/api/v1/files/new-avatar?sig=2',
          'registeredAt': null,
        }, 200);
      },
      (_) => ResponseBody.fromString('', 204),
    ]);
    final session = _buildSession(store: store, dio: dio);
    expect(await session.login(username: 'assignee', password: 'pw'), isNull);
    expect(session.me?.position, 'Tổ trưởng');

    final refreshed = await session.refreshProfile();
    expect(refreshed?.fullName, 'Refreshed Name');
    expect(refreshed?.yearOfBirth, isNull);
    expect(refreshed?.phone, isNull);

    final tempFile = javaTempMockFile();
    try {
      expect(await session.uploadAvatar(filePath: tempFile.path, fileName: 'a.png'), isNull);
      expect(session.me?.avatarUrl, '/api/v1/files/new-avatar?sig=2');
    } finally {
      if (tempFile.existsSync()) {
        tempFile.deleteSync();
      }
    }

    expect(await session.logout(), isNull);
    expect(session.me, isNull);
  });

  test('in-flight refreshProfile completing after onUnauthenticated does not restore me',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final completer = Completer<ResponseBody>();
    dio.httpClientAdapter = _CompleterAdapter(completer);
    final session = _buildSession(store: store, dio: dio)
      ..debugMarkAuthenticated(
        me: MeProfile.fromJson({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'assignee',
          'fullName': 'Old',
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

    final pendingRefresh = session.refreshProfile();
    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);
    completer.complete(_json({
      'id': '11111111-1111-1111-1111-111111111111',
      'username': 'assignee',
      'fullName': 'Stale',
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
    }, 200));
    expect(await pendingRefresh, isNull);
    expect(session.me, isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('updateProfile omits unedited fields (including fullName) and sends explicit nulls when included',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final sentPayloads = <Object?>[];
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (options) {
        sentPayloads.add(options.data);
        return _json({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Tên Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': 1990,
          'phone': '0909999999',
          'email': 'a@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
      (options) {
        sentPayloads.add(options.data);
        return _json({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Tên Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': 1990,
          'phone': null,
          'email': 'a@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
    ]);
    final session = _buildSession(store: store, dio: dio)
      ..debugMarkAuthenticated();

    expect(
      await session.updateProfile(includeFullName: true, fullName: 'Tên Mới'),
      isNull,
    );
    expect(sentPayloads[0], {'fullName': 'Tên Mới'});

    expect(
      await session.updateProfile(
        includePhone: true,
        phone: null,
      ),
      isNull,
    );
    expect(sentPayloads[1], {'phone': null});
  });

  test('updateProfile, uploadAvatar, and deleteAvatar return sessionEnded on 401',
      () async {
    final tempFile = javaTempMockFile();
    addTearDown(() {
      if (tempFile.existsSync()) {
        try {
          tempFile.deleteSync();
        } on PathAccessException {
          // Best-effort cleanup on Windows if Dio leaves stream closing.
        }
      }
    });

    for (final action in ['patch', 'upload', 'delete']) {
      final store = MemorySessionStore();
      await store.writeToken('tok');
      final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
      dio.httpClientAdapter = _ScriptedAdapter([
        (_) => _json({'code': 'UNAUTHENTICATED', 'message': 'Expired'}, 401),
      ]);
      late final AuthSession session;
      final api = ShellApi(
        baseUrl: 'http://example.test',
        sessionStore: store,
        forceUpdate: ForceUpdateController(),
        onUnauthenticated: () => session.onUnauthenticated(),
        dio: dio,
      );
      session = AuthSession(
        sessionStore: store,
        api: api,
        pushService: PushService(
          tokenSource: FakePushTokenSource(null),
          registrar: FakeDeviceTokenRegistrar(),
          router: NotificationRouter(),
        ),
      )..debugMarkAuthenticated();

      final ProfileFailure? failure = switch (action) {
        'patch' => await session.updateProfile(includeFullName: true, fullName: 'Tên Mới'),
        'upload' => await session.uploadAvatar(filePath: tempFile.path, fileName: 'a.png'),
        _ => await session.deleteAvatar(),
      };
      await Future<void>.delayed(Duration.zero);

      expect(failure, isNotNull, reason: 'Expected sessionEnded for $action');
      expect(failure!.sessionEnded, isTrue, reason: 'Expected sessionEnded for $action');
      expect(session.status, AuthStatus.unauthenticated);
    }
  });

  test('login returns sessionEnded without establishing session when epoch changes mid-request',
      () async {
    final store = MemorySessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final completer = Completer<ResponseBody>();
    dio.httpClientAdapter = _CompleterAdapter(completer);
    final session = _buildSession(store: store, dio: dio);

    final pendingLogin = session.login(username: 'assignee', password: 'pw');
    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);
    completer.complete(_json(_loginBody(mustChangePassword: false), 200));

    final failure = await pendingLogin;
    expect(failure, isNotNull);
    expect(failure!.sessionEnded, isTrue);
    expect(await store.readToken(), isNull);
    expect(session.me, isNull);
    expect(session.status, AuthStatus.unauthenticated);
  });

  test('login returns sessionEnded and clears token without restoring state when cleared during writeToken',
      () async {
    final store = _BlockingWriteSessionStore();
    final registrar = FakeDeviceTokenRegistrar();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json(_loginBody(mustChangePassword: false), 200),
    ]);
    final api = ShellApi(
      baseUrl: 'http://example.test',
      sessionStore: store,
      forceUpdate: ForceUpdateController(),
      dio: dio,
    );
    final session = AuthSession(
      sessionStore: store,
      api: api,
      pushService: PushService(
        tokenSource: FakePushTokenSource('fcm-stale'),
        registrar: registrar,
        router: NotificationRouter(),
      ),
    );

    final pendingLogin = session.login(username: 'assignee', password: 'pw');
    await store.writeStarted.future;

    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);
    // Clear waits behind the in-flight writeToken rather than racing ahead of it.
    expect(store.cleared, isFalse);

    store.releaseWrite.complete();
    final failure = await pendingLogin;
    expect(await store.readToken(), isNull);
    expect(store.cleared, isTrue);

    await Future<void>.delayed(Duration.zero);
    expect(failure, isNotNull);
    expect(failure!.sessionEnded, isTrue);
    expect(await store.readToken(), isNull);
    expect(session.me, isNull);
    expect(session.status, AuthStatus.unauthenticated);
    expect(registrar.registeredTokens, isEmpty);
  });

  test('cancelled login compensating clear does not wipe a newer queued login token',
      () async {
    final store = _BlockingWriteSessionStore();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json(_loginBody(mustChangePassword: false), 200),
      (_) => _json({
            'token': 'session-tok-2',
            'user': {
              'id': '22222222-2222-2222-2222-222222222222',
              'username': 'second',
              'fullName': 'Second User',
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
            },
          }, 200),
    ]);
    final api = ShellApi(
      baseUrl: 'http://example.test',
      sessionStore: store,
      forceUpdate: ForceUpdateController(),
      dio: dio,
    );
    final session = AuthSession(
      sessionStore: store,
      api: api,
      pushService: PushService(
        tokenSource: FakePushTokenSource('fcm-2'),
        registrar: FakeDeviceTokenRegistrar(),
        router: NotificationRouter(),
      ),
    );

    final firstLogin = session.login(username: 'assignee', password: 'pw');
    await store.writeStarted.future;

    session.onUnauthenticated();
    await Future<void>.delayed(Duration.zero);
    final secondLogin = session.login(username: 'second', password: 'pw');
    await Future<void>.delayed(Duration.zero);

    store.releaseWrite.complete();
    final firstFailure = await firstLogin;
    final secondFailure = await secondLogin;

    expect(firstFailure?.sessionEnded, isTrue);
    expect(secondFailure, isNull);
    expect(await store.readToken(), 'session-tok-2');
    expect(session.status, AuthStatus.authenticated);
    expect(session.me?.username, 'second');
  });

  test('forced changePassword clears cached me.mustChangePassword flag', () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _ScriptedAdapter([
      (_) => _json({
            'id': '11111111-1111-1111-1111-111111111111',
            'username': 'assignee',
            'fullName': 'Cán bộ A',
            'role': 'TASK_ASSIGNEE',
            'mustChangePassword': true,
            'unitId': null,
            'unitCode': null,
            'unitName': null,
            'position': 'Chuyên viên',
            'yearOfBirth': null,
            'phone': null,
            'email': null,
            'avatarUrl': null,
            'registeredAt': null,
          }, 200),
      (_) => ResponseBody.fromString('', 204),
    ]);
    final session = _buildSession(store: store, dio: dio);

    await session.bootstrap();
    expect(session.status, AuthStatus.mustChangePassword);
    expect(session.me?.mustChangePassword, isTrue);

    final failure = await session.changePassword(
      currentPassword: 'test-only-old',
      newPassword: 'test-only-new1',
      isVoluntary: false,
    );
    expect(failure, isNull);
    expect(session.status, AuthStatus.authenticated);
    expect(session.me?.mustChangePassword, isFalse);
    expect(session.me?.fullName, 'Cán bộ A');
    expect(session.me?.position, 'Chuyên viên');
  });

  test('in-flight refreshProfile completing after profile writes does not overwrite me',
      () async {
    final tempFile = javaTempMockFile();
    addTearDown(() {
      if (tempFile.existsSync()) {
        try {
          tempFile.deleteSync();
        } on PathAccessException {
          // Best-effort cleanup on Windows if Dio leaves stream closing.
        }
      }
    });

    Map<String, dynamic> meJson({
      required String phone,
      String? avatarUrl,
    }) =>
        {
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'assignee',
          'fullName': 'Cán bộ A',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': null,
          'phone': phone,
          'email': null,
          'avatarUrl': avatarUrl,
          'registeredAt': null,
        };

    for (final action in ['patch', 'upload', 'delete']) {
      final store = MemorySessionStore();
      await store.writeToken('tok');
      final staleGetCompleter = Completer<ResponseBody>();
      final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
      var getCount = 0;
      dio.httpClientAdapter = _DynamicAdapter((options) async {
        if (options.method == 'GET' && options.path == '/api/v1/me') {
          getCount++;
          if (getCount == 1) {
            return staleGetCompleter.future;
          }
          return _json(
            meJson(phone: '0903333444', avatarUrl: '/api/v1/files/latest?sig=9'),
            200,
          );
        }
        if (options.method == 'PATCH' && options.path == '/api/v1/me') {
          return _json(meJson(phone: '0909999888'), 200);
        }
        if (options.method == 'POST' && options.path == '/api/v1/me/avatar') {
          return _json(
            meJson(phone: '0901234567', avatarUrl: '/api/v1/files/new?sig=2'),
            200,
          );
        }
        if (options.method == 'DELETE' && options.path == '/api/v1/me/avatar') {
          return _json(meJson(phone: '0901234567', avatarUrl: null), 200);
        }
        return _json({'code': 'UNEXPECTED'}, 500);
      });
      final session = _buildSession(store: store, dio: dio)
        ..debugMarkAuthenticated(
          me: MeProfile.fromJson(
            meJson(phone: '0901234567', avatarUrl: '/api/v1/files/old?sig=1'),
          ),
        );

      final pendingRefresh = session.refreshProfile();
      final ProfileFailure? failure = switch (action) {
        'patch' => await session.updateProfile(includePhone: true, phone: '0909999888'),
        'upload' => await session.uploadAvatar(filePath: tempFile.path, fileName: 'a.png'),
        _ => await session.deleteAvatar(),
      };
      expect(failure, isNull, reason: 'Expected $action to succeed');

      var notified = 0;
      session.addListener(() => notified++);
      staleGetCompleter.complete(
        _json(meJson(phone: '0901234567', avatarUrl: '/api/v1/files/old?sig=1'), 200),
      );
      expect(await pendingRefresh, isNull, reason: 'Expected stale GET discarded for $action');
      expect(notified, 0, reason: 'Expected no listener notification for $action');
      switch (action) {
        case 'patch':
          expect(session.me?.phone, '0909999888');
        case 'upload':
          expect(session.me?.avatarUrl, '/api/v1/files/new?sig=2');
        default:
          expect(session.me?.avatarUrl, isNull);
      }

      // A refresh started after the write still applies normally.
      final fresh = await session.refreshProfile();
      expect(fresh?.phone, '0903333444');
      expect(session.me?.phone, '0903333444');
    }
  });

  test('in-flight refreshProfile still applies when updateProfile fails validation',
      () async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final getCompleter = Completer<ResponseBody>();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    dio.httpClientAdapter = _DynamicAdapter((options) async {
      if (options.method == 'GET' && options.path == '/api/v1/me') {
        return getCompleter.future;
      }
      return _json({
        'code': 'VALIDATION_FAILED',
        'message': 'Dữ liệu không hợp lệ.',
        'fields': [
          {'field': 'phone', 'message': 'Số điện thoại không hợp lệ.'},
        ],
      }, 400);
    });
    final session = _buildSession(store: store, dio: dio)
      ..debugMarkAuthenticated(
        me: MeProfile.fromJson({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'assignee',
          'fullName': 'Old',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': null,
          'unitCode': null,
          'unitName': null,
          'position': null,
          'yearOfBirth': null,
          'phone': '0901111111',
          'email': null,
          'avatarUrl': null,
          'registeredAt': null,
        }),
      );

    final pendingRefresh = session.refreshProfile();
    final failure = await session.updateProfile(includePhone: true, phone: 'bad');
    expect(failure?.fieldErrors['phone'], 'Số điện thoại không hợp lệ.');

    getCompleter.complete(_json({
      'id': '11111111-1111-1111-1111-111111111111',
      'username': 'assignee',
      'fullName': 'From Server',
      'role': 'TASK_ASSIGNEE',
      'mustChangePassword': false,
      'unitId': null,
      'unitCode': null,
      'unitName': null,
      'position': null,
      'yearOfBirth': null,
      'phone': '0902222222',
      'email': null,
      'avatarUrl': null,
      'registeredAt': null,
    }, 200));
    final refreshed = await pendingRefresh;
    expect(refreshed?.phone, '0902222222');
    expect(session.me?.phone, '0902222222');
  });
}

File javaTempMockFile() {
  final file = File('${Directory.systemTemp.path}/wrms_avatar_test_${DateTime.now().microsecondsSinceEpoch}.png');
  file.writeAsBytesSync(const [1, 2, 3, 4]);
  return file;
}

class _DynamicAdapter implements HttpClientAdapter {
  _DynamicAdapter(this.handler);

  final Future<ResponseBody> Function(RequestOptions options) handler;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) =>
      handler(options);
}

class _CompleterAdapter implements HttpClientAdapter {
  _CompleterAdapter(this.completer);

  final Completer<ResponseBody> completer;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) =>
      completer.future;
}

class _BlockingWriteSessionStore extends SessionStore {
  final Completer<void> writeStarted = Completer<void>();
  final Completer<void> releaseWrite = Completer<void>();
  String? _token;
  bool cleared = false;

  @override
  Future<String?> readToken() async => _token;

  @override
  Future<void> writeToken(String token) async {
    if (!writeStarted.isCompleted) {
      writeStarted.complete();
    }
    await releaseWrite.future;
    _token = token;
    notifyListeners();
  }

  @override
  Future<void> clear() async {
    cleared = true;
    _token = null;
    notifyListeners();
  }
}
