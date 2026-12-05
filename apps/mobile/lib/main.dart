import 'package:material_ui/material_ui.dart';

import 'app.dart';
import 'shell/session/secure_session_store.dart';
import 'shell/shell_scope.dart';

/// Default API base for local Compose / emulator → host loopback.
const String kDefaultApiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080',
);

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  final scope = ShellScope.create(
    baseUrl: kDefaultApiBaseUrl,
    sessionStore: SecureSessionStore(),
  );

  // Session + FCM registration: real login is Story 1.6. For local shell checks,
  // call `scope.devSessionClient.issueTaskAssigneeSession()` then
  // `scope.pushService.syncTokenAfterSession()` (fake token until Firebase M6).

  runApp(WrmsApp(scope: scope));
}
