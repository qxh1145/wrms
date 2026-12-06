import 'dart:async';

import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';

import 'app.dart';
import 'shell/app_version.dart';
import 'shell/config/app_config.dart';
import 'shell/session/secure_session_store.dart';
import 'shell/shell_scope.dart';

/// Default API base for local Compose / emulator → host loopback.
const String kDefaultApiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080',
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

  final scope = ShellScope.create(
    baseUrl: kDefaultApiBaseUrl,
    sessionStore: sessionStore,
    dio: dio,
    configSource: HttpAppConfigSource(() async {
      final response = await dio.get<Map<String, dynamic>>('/api/v1/config');
      return response.data ?? const <String, dynamic>{};
    }),
    onUnauthenticated: () => unawaited(sessionStore.clear()),
  );

  // Session + FCM registration: real login is Story 1.6. For local shell checks,
  // call `scope.devSessionClient.issueTaskAssigneeSession()` then
  // `scope.pushService.syncTokenAfterSession()` (fake token until Firebase M6).

  runApp(WrmsApp(scope: scope));
}
