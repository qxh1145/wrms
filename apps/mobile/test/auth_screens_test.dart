import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:image_picker/image_picker.dart';
import 'package:material_ui/material_ui.dart';
import 'package:wrms/auth/auth_copy.dart';
import 'package:wrms/auth/auth_gate.dart';
import 'package:wrms/auth/auth_session.dart';
import 'package:wrms/auth/auth_ui.dart';
import 'package:wrms/auth/change_password_screen.dart';
import 'package:wrms/auth/force_password_change_screen.dart';
import 'package:wrms/auth/login_screen.dart';
import 'package:wrms/profile/avatar_picker_port.dart';
import 'package:wrms/profile/profile_screen.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_service.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';

class _JsonAdapter implements HttpClientAdapter {
  _JsonAdapter(this.status, this.body);

  final int status;
  final Map<String, dynamic> body;
  int calls = 0;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    calls++;
    return ResponseBody.fromString(
      jsonEncode(body),
      status,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
}

AuthSession _session(_JsonAdapter adapter) {
  final store = MemorySessionStore();
  final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
    ..httpClientAdapter = adapter;
  return AuthSession(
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
  );
}

Widget _host(Widget child) => MaterialApp(home: child);

final _submitButton =
    find.widgetWithText(FilledButton, AuthCopy.changePasswordButton);

class _OfflineAdapter extends _JsonAdapter {
  _OfflineAdapter() : super(0, const {});

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    calls++;
    throw DioException(
      requestOptions: options,
      type: DioExceptionType.connectionError,
    );
  }
}

/// Red-border state of the username and password fields, in order.
List<bool> _markedFields(WidgetTester tester) => tester
    .widgetList<AuthTextField>(find.byType(AuthTextField))
    .map((field) => field.hasError || field.errorText != null)
    .toList();

Future<void> _submitLogin(WidgetTester tester, _JsonAdapter adapter) async {
  await tester.pumpWidget(_host(LoginScreen(authSession: _session(adapter))));
  await tester.enterText(find.byType(TextField).at(0), 'tuan.nv');
  await tester.enterText(find.byType(TextField).at(1), 'test-only-pass');
  await tester.tap(find.text(AuthCopy.loginButton));
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('login shows ApiError message in the error callout',
      (tester) async {
    final adapter = _JsonAdapter(403, {
      'code': 'ACCOUNT_LOCKED',
      'message': 'Tài khoản đang bị khóa. Liên hệ Admin của phường.',
    });
    await tester.pumpWidget(
      _host(LoginScreen(authSession: _session(adapter))),
    );

    await tester.enterText(find.byType(TextField).at(0), 'tuan.nv');
    await tester.enterText(find.byType(TextField).at(1), 'test-only-pass');
    await tester.tap(find.text(AuthCopy.loginButton));
    await tester.pumpAndSettle();

    expect(
      find.text('Tài khoản đang bị khóa. Liên hệ Admin của phường.'),
      findsOneWidget,
    );
    expect(find.byIcon(Icons.cancel_outlined), findsOneWidget);
    expect(find.text(AuthCopy.helpAdmin), findsOneWidget);
    expect(_markedFields(tester), [false, false]);
  });

  testWidgets('login wrong credentials marks both fields', (tester) async {
    final adapter = _JsonAdapter(401, {
      'code': 'UNAUTHENTICATED',
      'message': 'Tên đăng nhập hoặc mật khẩu không đúng.',
    });
    await _submitLogin(tester, adapter);

    expect(
      find.text('Tên đăng nhập hoặc mật khẩu không đúng.'),
      findsOneWidget,
    );
    expect(_markedFields(tester), [true, true]);
  });

  for (final (status, code) in const [
    (403, 'WRONG_PLATFORM'),
    (403, 'ACCOUNT_LOCKED'),
    (429, 'LOGIN_LOCKED'),
    (500, 'INTERNAL_ERROR'),
  ]) {
    testWidgets('login $code shows message without marking fields',
        (tester) async {
      final adapter = _JsonAdapter(status, {
        'code': code,
        'message': 'Thông báo $code',
      });
      await _submitLogin(tester, adapter);

      expect(find.text('Thông báo $code'), findsOneWidget);
      expect(_markedFields(tester), [false, false]);
    });
  }

  testWidgets('login offline shows message without marking fields',
      (tester) async {
    await _submitLogin(tester, _OfflineAdapter());

    expect(find.text(AuthCopy.offlineAction), findsOneWidget);
    expect(_markedFields(tester), [false, false]);
  });

  testWidgets('login validates empty username before calling API',
      (tester) async {
    final adapter = _JsonAdapter(200, {});
    await tester.pumpWidget(
      _host(LoginScreen(authSession: _session(adapter))),
    );

    await tester.tap(find.text(AuthCopy.loginButton));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.usernameRequired), findsOneWidget);
    expect(_markedFields(tester), [true, false]);
    expect(adapter.calls, 0);
  });

  testWidgets('login validates empty password before calling API',
      (tester) async {
    final adapter = _JsonAdapter(200, {});
    await tester.pumpWidget(
      _host(LoginScreen(authSession: _session(adapter))),
    );

    await tester.enterText(find.byType(TextField).at(0), 'tuan.nv');
    await tester.tap(find.text(AuthCopy.loginButton));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.passwordEmpty), findsOneWidget);
    expect(_markedFields(tester), [false, true]);
    expect(adapter.calls, 0);
  });

  testWidgets('change password shows banner with logout and per-field errors',
      (tester) async {
    final adapter = _JsonAdapter(204, {});
    await tester.pumpWidget(
      _host(ForcePasswordChangeScreen(authSession: _session(adapter))),
    );

    expect(find.text(AuthCopy.passwordRequired), findsOneWidget);
    expect(find.text(AuthCopy.logoutButton), findsOneWidget);

    await tester.enterText(find.byType(TextField).at(0), '123456');
    await tester.enterText(find.byType(TextField).at(1), '123');
    await tester.enterText(find.byType(TextField).at(2), '1234');
    await tester.tap(_submitButton);
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.passwordRule), findsOneWidget);
    expect(find.text(AuthCopy.passwordMismatch), findsOneWidget);
    expect(adapter.calls, 0);
  });

  testWidgets('change password shows server field error under current field',
      (tester) async {
    final adapter = _JsonAdapter(400, {
      'code': 'VALIDATION_FAILED',
      'message': 'Dữ liệu không hợp lệ.',
      'fields': [
        {
          'field': 'currentPassword',
          'message': 'Mật khẩu hiện tại không đúng.',
        },
      ],
    });
    await tester.pumpWidget(
      _host(ForcePasswordChangeScreen(authSession: _session(adapter))),
    );

    await tester.enterText(find.byType(TextField).at(0), 'test-only-old');
    await tester.enterText(find.byType(TextField).at(1), 'test-only-new1');
    await tester.enterText(find.byType(TextField).at(2), 'test-only-new1');
    await tester.tap(_submitButton);
    await tester.pumpAndSettle();

    expect(find.text('Mật khẩu hiện tại không đúng.'), findsOneWidget);
    expect(find.text('Dữ liệu không hợp lệ.'), findsNothing);
    expect(adapter.calls, 1);
  });

  testWidgets('voluntary ChangePasswordScreen shows passwordHint, back AppBar, and pops true on success',
      (tester) async {
    final adapter = _JsonAdapter(204, {});
    final session = _session(adapter)..debugMarkAuthenticated();
    bool? poppedResult;
    await tester.pumpWidget(
      _host(
        Builder(
          builder: (context) => Scaffold(
            body: TextButton(
              onPressed: () async {
                poppedResult = await Navigator.of(context).push<bool>(
                  MaterialPageRoute<bool>(
                    builder: (_) => ChangePasswordScreen(authSession: session),
                  ),
                );
              },
              child: const Text('Open'),
            ),
          ),
        ),
      ),
    );
    await tester.tap(find.text('Open'));
    await tester.pumpAndSettle();

    expect(find.byType(AppBar), findsOneWidget);
    expect(find.text(AuthCopy.passwordHint), findsOneWidget);
    expect(find.text(AuthCopy.passwordRequired), findsNothing);
    expect(find.text(AuthCopy.logoutButton), findsNothing);

    await tester.enterText(find.byType(TextField).at(0), 'test-only-old');
    await tester.enterText(find.byType(TextField).at(1), 'test-only-new1');
    await tester.enterText(find.byType(TextField).at(2), 'test-only-new1');
    await tester.tap(_submitButton);
    await tester.pumpAndSettle();

    expect(poppedResult, isTrue);
    expect(find.text('Open'), findsOneWidget);
  });

  testWidgets('ProfileScreen displays read-only fields, validates, saves profile, uploads/deletes avatar, and navigates to change password',
      (tester) async {
    final tempAvatar = File('${Directory.systemTemp.path}/wrms_screen_avatar_${DateTime.now().microsecondsSinceEpoch}.png')
      ..writeAsBytesSync(const [1, 2, 3]);
    addTearDown(() async {
      if (tempAvatar.existsSync()) {
        try {
          tempAvatar.deleteSync();
        } on PathAccessException {
          // Best-effort cleanup on Windows if Dio's mock adapter left the read stream closing.
        }
      }
    });

    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _SequentialProfileAdapter([
      (options) {
        expect(options.method, 'GET');
        expect(options.path, '/api/v1/me');
        return _jsonResponse({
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
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
      (options) {
        expect(options.method, 'PATCH');
        final data = Map<String, dynamic>.from(options.data as Map);
        expect(data['fullName'], 'Nguyễn Văn Mới');
        expect(data.containsKey('yearOfBirth'), isFalse);
        expect(data.containsKey('phone'), isFalse);
        return _jsonResponse({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Nguyễn Văn Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': '22222222-2222-2222-2222-222222222222',
          'unitCode': 'KTHTDT',
          'unitName': 'Phòng KTHTDT',
          'position': 'Chuyên viên',
          'yearOfBirth': 1990,
          'phone': '0901234567',
          'email': 'cb@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
      (options) {
        expect(options.method, 'POST');
        expect(options.path, '/api/v1/me/avatar');
        return _jsonResponse({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Nguyễn Văn Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': '22222222-2222-2222-2222-222222222222',
          'unitCode': 'KTHTDT',
          'unitName': 'Phòng KTHTDT',
          'position': 'Chuyên viên',
          'yearOfBirth': 1990,
          'phone': '0901234567',
          'email': 'cb@hoaxuan.gov.vn',
          'avatarUrl': '/api/v1/files/a2?sig=ok',
          'registeredAt': null,
        }, 200);
      },
      (options) {
        expect(options.method, 'DELETE');
        expect(options.path, '/api/v1/me/avatar');
        return _jsonResponse({
          'id': '11111111-1111-1111-1111-111111111111',
          'username': 'cb.ktht',
          'fullName': 'Nguyễn Văn Mới',
          'role': 'TASK_ASSIGNEE',
          'mustChangePassword': false,
          'unitId': '22222222-2222-2222-2222-222222222222',
          'unitCode': 'KTHTDT',
          'unitName': 'Phòng KTHTDT',
          'position': 'Chuyên viên',
          'yearOfBirth': 1990,
          'phone': '0901234567',
          'email': 'cb@hoaxuan.gov.vn',
          'avatarUrl': null,
          'registeredAt': null,
        }, 200);
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
    final session = AuthSession(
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
    );
    session.debugMarkAuthenticated(
      me: MeProfile.fromJson({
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
        'avatarUrl': null,
        'registeredAt': null,
      }),
    );

    await tester.pumpWidget(
      _host(
        Scaffold(
          body: ProfileScreen(
            authSession: session,
            avatarPicker: _FakeAvatarPicker(
              PickedAvatarFile(path: tempAvatar.path, name: 'avatar.png'),
            ),
          ),
        ),
      ),
    );

    expect(find.text('cb.ktht'), findsOneWidget);
    expect(find.text('Phòng KTHTDT'), findsOneWidget);
    expect(find.text('Chuyên viên'), findsOneWidget);
    expect(find.text(AuthCopy.logoutButton), findsOneWidget);

    // Client validation catches invalid email before hitting API.
    await tester.enterText(find.byType(TextField).at(3), 'bad-email');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    expect(find.text(AuthCopy.emailInvalid), findsOneWidget);
    expect(adapter.calls, 1);

    await tester.enterText(find.byType(TextField).at(3), 'cb@hoaxuan.gov.vn');
    await tester.enterText(find.byType(TextField).at(0), 'Nguyễn Văn Mới');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    expect(find.text(AuthCopy.profileSaved), findsOneWidget);
    expect(session.me?.fullName, 'Nguyễn Văn Mới');

    // Pick & upload avatar via gallery sheet, then delete.
    await tester.ensureVisible(find.text(AuthCopy.changeAvatarButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.changeAvatarButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.pickFromGallery));
    await tester.pump();
    for (var i = 0; i < 30 && session.me?.avatarUrl == null; i++) {
      await tester.runAsync(() => Future<void>.delayed(const Duration(milliseconds: 20)));
      await tester.pump();
    }
    await tester.pump(const Duration(milliseconds: 500));
    await tester.pump(const Duration(milliseconds: 500));
    expect(adapter.calls, 3, reason: 'uploadAvatar should have called adapter');
    expect(find.text(AuthCopy.avatarUpdated), findsOneWidget);
    expect(session.me?.avatarUrl, '/api/v1/files/a2?sig=ok');

    // Empty baseUrl returns null avatarUrl so remove button is hidden unless baseUrl is set; test direct deleteAvatar state update too.
    expect(await tester.runAsync(() => session.deleteAvatar()), isNull);
    await tester.pumpAndSettle();
    expect(session.me?.avatarUrl, isNull);

    // Opens voluntary ChangePasswordScreen.
    await tester.ensureVisible(find.text(AuthCopy.changePasswordButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.changePasswordButton));
    await tester.pumpAndSettle();
    expect(find.text(AuthCopy.passwordHint), findsOneWidget);
  });

  testWidgets('ProfileScreen does not show success snackbar when PATCH /me returns 401',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _SequentialProfileAdapter([
      (_) => _jsonResponse(_sampleMeJson(fullName: 'Cán bộ A'), 200),
      (_) => _jsonResponse({'code': 'UNAUTHENTICATED', 'message': 'Expired'}, 401),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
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
    )..debugMarkAuthenticated(me: MeProfile.fromJson(_sampleMeJson(fullName: 'Cán bộ A')));

    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: session))));
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField).at(0), 'Cán bộ B');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.profileSaved), findsNothing);
    expect(session.status, AuthStatus.unauthenticated);
  });

  testWidgets('ProfileScreen refreshes GET /me at most once per tab open even when signed avatar URL changes',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    var getCalls = 0;
    final adapter = _SequentialProfileAdapter(
      List.generate(
        20,
        (_) => (options) {
          getCalls++;
          expect(options.method, 'GET');
          return _jsonResponse(
            _sampleMeJson(avatarUrl: '/api/v1/files/a1?sig=fresh-$getCalls'),
            200,
          );
        },
      ),
    );
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
    final session = AuthSession(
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
        me: MeProfile.fromJson(
          _sampleMeJson(avatarUrl: '/api/v1/files/a1?sig=expired'),
        ),
      );

    await tester.pumpWidget(
      _host(
        Scaffold(
          body: ProfileScreen(
            authSession: session,
            baseUrl: 'http://example.test',
          ),
        ),
      ),
    );
    for (var i = 0; i < 100; i++) {
      await tester.pump(const Duration(milliseconds: 50));
    }
    // Initial GET /me plus one automatic retry even when each response returns a new signed URL.
    expect(getCalls, 2);

    // Repeating error must not loop.
    final avatarAgain = tester.widget<CircleAvatar>(find.byType(CircleAvatar));
    avatarAgain.onForegroundImageError?.call(Exception('404'), StackTrace.empty);
    await tester.pumpAndSettle();
    expect(getCalls, 2);
  });

  testWidgets('ProfileScreen omits untouched fullName on save and warns when refresh fails with cached profile',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    Map<String, dynamic>? sentPatch;
    final adapter = _SequentialProfileAdapter([
      (_) => _jsonResponse({'code': 'INTERNAL_ERROR', 'message': 'boom'}, 500),
      (options) {
        expect(options.method, 'PATCH');
        expect(options.path, '/api/v1/me');
        sentPatch = Map<String, dynamic>.from(options.data as Map);
        return _jsonResponse(
          {
            ..._sampleMeJson(fullName: 'Tên Admin Đã Sửa'),
            'phone': '0908888777',
          },
          200,
        );
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
    final session = AuthSession(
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
        me: MeProfile.fromJson(_sampleMeJson(fullName: 'Tên Cũ Trong Cache')),
      );

    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: session))));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.profileRefreshFailed), findsOneWidget);
    expect(find.text(AuthCopy.bootstrapRetry), findsOneWidget);

    await tester.enterText(find.byType(TextField).at(2), '0908888777');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();

    expect(sentPatch, {'phone': '0908888777'});
    expect(session.me?.fullName, 'Tên Admin Đã Sửa');
    expect(find.text(AuthCopy.profileSaved), findsOneWidget);
  });

  testWidgets('ProfileScreen reloads new authSession even while previous session load is still in flight',
      (tester) async {
    final completerA = Completer<ResponseBody>();
    final sessionA = _sessionWithAdapter(
      _CompleterProfileAdapter(completerA),
    )..debugMarkAuthenticated(
        me: MeProfile.fromJson(_sampleMeJson(fullName: 'Tài khoản A')),
      );
    var sessionBGetCalls = 0;
    final sessionB = _sessionWithAdapter(
      _SequentialProfileAdapter([
        (options) {
          sessionBGetCalls++;
          expect(options.method, 'GET');
          return _jsonResponse(
            {
              ..._sampleMeJson(fullName: 'Tài khoản B Mới'),
              'username': 'cb.b',
            },
            200,
          );
        },
      ]),
    )..debugMarkAuthenticated(
        me: MeProfile.fromJson({
          ..._sampleMeJson(fullName: 'Tài khoản B Cũ'),
          'username': 'cb.b',
        }),
      );

    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: sessionA))));
    await tester.pump();
    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: sessionB))));
    await tester.pumpAndSettle();

    expect(sessionBGetCalls, 1);
    expect(find.text('cb.b'), findsOneWidget);
    expect(find.text('Tài khoản B Mới'), findsOneWidget);

    completerA.complete(_jsonResponse(_sampleMeJson(fullName: 'Tài khoản A Trễ'), 200));
    await tester.pumpAndSettle();
    expect(find.text('Tài khoản B Mới'), findsOneWidget);
  });

  testWidgets('ProfileScreen skips client validation on untouched invalid stored year/phone/email',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    Map<String, dynamic>? sentPatch;
    final legacyMe = {
      ..._sampleMeJson(fullName: 'Tên Cũ'),
      'yearOfBirth': 1800,
      'phone': 'abc',
      'email': 'invalid-email',
    };
    final adapter = _SequentialProfileAdapter([
      (_) => _jsonResponse(legacyMe, 200),
      (options) {
        expect(options.method, 'PATCH');
        sentPatch = Map<String, dynamic>.from(options.data as Map);
        return _jsonResponse({...legacyMe, 'fullName': 'Tên Đã Đổi'}, 200);
      },
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
    final session = AuthSession(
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
    )..debugMarkAuthenticated(me: MeProfile.fromJson(legacyMe));

    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: session))));
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField).at(0), 'Tên Đã Đổi');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();

    expect(sentPatch, {'fullName': 'Tên Đã Đổi'});
    expect(find.text(AuthCopy.yearOfBirthInvalid), findsNothing);
    expect(find.text(AuthCopy.phoneInvalid), findsNothing);
    expect(find.text(AuthCopy.emailInvalid), findsNothing);
    expect(find.text(AuthCopy.profileSaved), findsOneWidget);
  });

  testWidgets('AuthGate pops pushed ChangePasswordScreen back to LoginScreen on 401',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final adapter = _SequentialProfileAdapter([
      (_) => _jsonResponse(_sampleMeJson(), 200),
      (_) => _jsonResponse({'code': 'UNAUTHENTICATED', 'message': 'Expired'}, 401),
    ]);
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;
    late final AuthSession session;
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: store,
      dio: dio,
      configSource: _StubConfigSource(),
      onUnauthenticated: () => session.onUnauthenticated(),
    );
    session = AuthSession(
      sessionStore: store,
      api: scope.api,
      pushService: PushService(
        tokenSource: FakePushTokenSource(null),
        registrar: FakeDeviceTokenRegistrar(),
        router: NotificationRouter(),
      ),
    )..debugMarkAuthenticated(me: MeProfile.fromJson(_sampleMeJson()));

    await tester.pumpWidget(
      MaterialApp(home: AuthGate(scope: scope, authSession: session)),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text(AuthCopy.profileTab));
    await tester.pumpAndSettle();
    await tester.ensureVisible(find.text(AuthCopy.changePasswordButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.changePasswordButton));
    await tester.pumpAndSettle();
    expect(find.byType(ChangePasswordScreen), findsOneWidget);

    await tester.enterText(find.byType(TextField).at(0), 'test-only-old');
    await tester.enterText(find.byType(TextField).at(1), 'test-only-new1');
    await tester.enterText(find.byType(TextField).at(2), 'test-only-new1');
    await tester.tap(_submitButton);
    await tester.pumpAndSettle();

    expect(session.status, AuthStatus.unauthenticated);
    expect(find.byType(ChangePasswordScreen), findsNothing);
    expect(find.byType(LoginScreen), findsOneWidget);
  });

  testWidgets('ProfileScreen keeps saved phone and shows no refresh error when stale GET /me finishes late',
      (tester) async {
    final staleGetCompleter = Completer<ResponseBody>();
    final session = _sessionWithAdapter(
      _DynamicProfileAdapter((options) async {
        if (options.method == 'GET' && options.path == '/api/v1/me') {
          return staleGetCompleter.future;
        }
        if (options.method == 'PATCH' && options.path == '/api/v1/me') {
          return _jsonResponse(
            {..._sampleMeJson(), 'phone': '0909999888'},
            200,
          );
        }
        return _jsonResponse({'code': 'UNEXPECTED'}, 500);
      }),
    )..debugMarkAuthenticated(
        me: MeProfile.fromJson(_sampleMeJson()),
      );

    await tester.pumpWidget(_host(Scaffold(body: ProfileScreen(authSession: session))));
    await tester.pump();

    await tester.enterText(find.byType(TextField).at(2), '0909999888');
    await tester.ensureVisible(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.saveProfileButton));
    await tester.pumpAndSettle();
    expect(find.text(AuthCopy.profileSaved), findsOneWidget);
    expect(session.me?.phone, '0909999888');

    staleGetCompleter.complete(_jsonResponse(_sampleMeJson(), 200));
    await tester.pumpAndSettle();

    expect(session.me?.phone, '0909999888');
    expect(tester.widget<TextField>(find.byType(TextField).at(2)).controller?.text, '0909999888');
    expect(find.text(AuthCopy.profileRefreshFailed), findsNothing);
  });

  test('ImagePickerAvatarPort constrains image dimensions and quality', () async {
    final fakePicker = _RecordingImagePicker();
    final port = ImagePickerAvatarPort(picker: fakePicker);

    await port.pickFromGallery();
    await port.takePhoto();

    expect(fakePicker.calls, [
      (ImageSource.gallery, 1024.0, 1024.0, 85),
      (ImageSource.camera, 1024.0, 1024.0, 85),
    ]);
  });
}

Map<String, dynamic> _sampleMeJson({
  String fullName = 'Nguyễn Văn Cũ',
  String? avatarUrl,
}) =>
    {
      'id': '11111111-1111-1111-1111-111111111111',
      'username': 'cb.ktht',
      'fullName': fullName,
      'role': 'TASK_ASSIGNEE',
      'mustChangePassword': false,
      'unitId': '22222222-2222-2222-2222-222222222222',
      'unitCode': 'KTHTDT',
      'unitName': 'Phòng KTHTDT',
      'position': 'Chuyên viên',
      'yearOfBirth': 1990,
      'phone': '0901234567',
      'email': 'cb@hoaxuan.gov.vn',
      'avatarUrl': avatarUrl,
      'registeredAt': null,
    };

class _StubConfigSource implements AppConfigSource {
  @override
  Future<AppConfig> load() async => const AppConfig(
        sourceUrl: 'https://git.example/wrms',
        commit: 'abc1234',
      );
}

class _RecordingImagePicker extends ImagePicker {
  final List<(ImageSource, double?, double?, int?)> calls = [];

  @override
  Future<XFile?> pickImage({
    required ImageSource source,
    double? maxWidth,
    double? maxHeight,
    int? imageQuality,
    CameraDevice preferredCameraDevice = CameraDevice.rear,
    bool requestFullMetadata = true,
  }) async {
    calls.add((source, maxWidth, maxHeight, imageQuality));
    return XFile('/tmp/avatar.jpg', name: 'avatar.jpg');
  }
}

class _FakeAvatarPicker implements AvatarPickerPort {
  _FakeAvatarPicker(this.file);

  final PickedAvatarFile file;

  @override
  Future<PickedAvatarFile?> pickFromGallery() async => file;

  @override
  Future<PickedAvatarFile?> takePhoto() async => file;
}

ResponseBody _jsonResponse(Map<String, dynamic> body, int status) =>
    ResponseBody.fromString(
      jsonEncode(body),
      status,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );

class _SequentialProfileAdapter implements HttpClientAdapter {
  _SequentialProfileAdapter(this.handlers);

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

class _CompleterProfileAdapter implements HttpClientAdapter {
  _CompleterProfileAdapter(this.completer);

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

class _DynamicProfileAdapter implements HttpClientAdapter {
  _DynamicProfileAdapter(this.handler);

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

AuthSession _sessionWithAdapter(HttpClientAdapter adapter) {
  final store = MemorySessionStore();
  final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
    ..httpClientAdapter = adapter;
  return AuthSession(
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
  );
}
