import 'dart:async';

import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';

import 'app.dart';
import 'shell/app_version.dart';
import 'shell/session/secure_session_store.dart';
import 'shell/shell_scope.dart';

/// Default API base for local Compose / emulator → host loopback.
const String kDefaultApiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080',
);

/// Git commit SHA passed at release build time (`--dart-define=BUILD_COMMIT=<sha>`).
const String kBuildCommit = String.fromEnvironment(
  'BUILD_COMMIT',
  defaultValue: 'local-dev',
);

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await loadAppVersion();

  final sessionStore = SecureSessionStore();
  final dio = Dio(
    BaseOptions(
      baseUrl: kDefaultApiBaseUrl,
      connectTimeout: const Duration(seconds: 15),
      receiveTimeout: const Duration(seconds: 30),
    ),
  );

  // Use ShellScope's default HttpAppConfigSource so GET /config keeps
  // skipUnauthenticated: true (401 must not wipe the stored session).
  final scope = ShellScope.create(
    baseUrl: kDefaultApiBaseUrl,
    sessionStore: sessionStore,
    dio: dio,
    onUnauthenticated: () => unawaited(sessionStore.clear()),
  );

  // Session + FCM registration: real login is Story 1.6. For local shell checks,
  // call `scope.devSessionClient.issueTaskAssigneeSession()` then
  // `scope.pushService.syncTokenAfterSession()` (fake token until Firebase M6).

  runApp(WrmsApp(scope: scope));
}
