import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/app.dart';
import 'package:wrms/auth/auth_copy.dart';
import 'package:wrms/auth/auth_session.dart';
import 'package:wrms/shell/config/app_config.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/push_service.dart';
import 'package:wrms/shell/session/memory_session_store.dart';
import 'package:wrms/shell/shell_scope.dart';

class _MeAdapter implements HttpClientAdapter {
  _MeAdapter(this.body);

  final String body;
  int logoutCalls = 0;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    if (options.path.contains('/auth/logout') && options.method == 'POST') {
      logoutCalls++;
      return ResponseBody.fromString('', 204);
    }
    if (options.path.contains('/me') && options.method == 'GET') {
      return ResponseBody.fromString(
        body,
        200,
        headers: {
          Headers.contentTypeHeader: [Headers.jsonContentType],
        },
      );
    }
    return ResponseBody.fromString('{}', 404);
  }
}

void main() {
  testWidgets('shows login when there is no session', (tester) async {
    final store = MemorySessionStore();
    late AuthSession authSession;
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: store,
      configSource: FakeAppConfigSource(),
      deviceTokenRegistrar: FakeDeviceTokenRegistrar(),
      pushTokenSource: FakePushTokenSource(null),
      onUnauthenticated: () => authSession.onUnauthenticated(),
    );
    authSession = AuthSession(
      sessionStore: store,
      api: scope.api,
      pushService: scope.pushService,
    );

    await tester.pumpWidget(WrmsApp(scope: scope, authSession: authSession));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.loginButton), findsOneWidget);
    expect(find.textContaining('Vỏ mobile sẵn sàng'), findsNothing);
  });

  testWidgets('shows shell home after bootstrap with valid session',
      (tester) async {
    final store = MemorySessionStore();
    await store.writeToken('tok');
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final adapter = _MeAdapter(
      '{"id":"11111111-1111-1111-1111-111111111111","username":"a","fullName":"A","role":"TASK_ASSIGNEE","mustChangePassword":false,"unitId":null,"unitCode":null,"unitName":null,"position":null,"yearOfBirth":null,"phone":null,"email":null,"avatarUrl":null,"registeredAt":null}',
    );
    dio.httpClientAdapter = adapter;

    late AuthSession authSession;
    final scope = ShellScope.create(
      baseUrl: 'http://example.test',
      sessionStore: store,
      configSource: FakeAppConfigSource(
        sourceUrl: 'https://git.example/wrms',
        commit: 'deadbeef',
      ),
      deviceTokenRegistrar: FakeDeviceTokenRegistrar(),
      pushTokenSource: FakePushTokenSource(null),
      dio: dio,
      onUnauthenticated: () => authSession.onUnauthenticated(),
    );
    authSession = AuthSession(
      sessionStore: store,
      api: scope.api,
      pushService: scope.pushService,
    );

    await tester.pumpWidget(WrmsApp(scope: scope, authSession: authSession));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.pendingTab), findsWidgets);
    expect(find.text(AuthCopy.tasksTab), findsOneWidget);
    expect(find.text(AuthCopy.notificationsTab), findsOneWidget);
    expect(find.text(AuthCopy.profileTab), findsOneWidget);
    expect(find.text(AuthCopy.logoutButton), findsNothing);
    expect(find.byTooltip('Giới thiệu'), findsOneWidget);

    await tester.tap(find.text(AuthCopy.profileTab));
    await tester.pumpAndSettle();

    expect(find.text(AuthCopy.logoutButton), findsOneWidget);
    await tester.ensureVisible(find.text(AuthCopy.logoutButton));
    await tester.pumpAndSettle();
    await tester.tap(find.text(AuthCopy.logoutButton));
    await tester.pumpAndSettle();

    expect(adapter.logoutCalls, 1);
    expect(await store.readToken(), isNull);
    expect(find.text(AuthCopy.loginButton), findsOneWidget);
  });
}
