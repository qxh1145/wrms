import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:wrms/auth/auth_copy.dart';
import 'package:wrms/auth/auth_session.dart';
import 'package:wrms/auth/force_password_change_screen.dart';
import 'package:wrms/auth/login_screen.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_service.dart';
import 'package:wrms/shell/session/memory_session_store.dart';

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
}
