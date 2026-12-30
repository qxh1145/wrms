import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';

import 'app.dart';
import 'auth/auth_session.dart';
import 'shell/app_version.dart';
import 'shell/session/secure_session_store.dart';
import 'shell/shell_scope.dart';

export 'shell/app_version.dart' show kBuildCommit;

/// Default API base for local Compose / emulator → host loopback.
const String kDefaultApiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080',
);

/// `--dart-define=USE_REAL_FCM=true` registers the real FCM token with the API;
/// off by default so builds without `google-services.json` use the fake token.
const bool kUseRealFcm = bool.fromEnvironment('USE_REAL_FCM');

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

  late final AuthSession authSession;
  // Use ShellScope's default HttpAppConfigSource so GET /config keeps
  // skipUnauthenticated: true (401 must not wipe the stored session).
  final scope = ShellScope.create(
    baseUrl: kDefaultApiBaseUrl,
    sessionStore: sessionStore,
    dio: dio,
    onUnauthenticated: () => authSession.onUnauthenticated(),
    useRealFcm: kUseRealFcm,
  );
  authSession = AuthSession(
    sessionStore: sessionStore,
    api: scope.api,
    pushService: scope.pushService,
  );

  runApp(WrmsApp(scope: scope, authSession: authSession));
}
