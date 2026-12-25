import 'package:material_ui/material_ui.dart';

import '../shell/shell_scope.dart';
import '../shell/ui/shell_home_screen.dart';
import 'auth_copy.dart';
import 'auth_session.dart';
import 'force_password_change_screen.dart';
import 'login_screen.dart';

/// Switches between bootstrap, Mobile-1, Mobile-2, and the authenticated shell.
class AuthGate extends StatelessWidget {
  const AuthGate({
    super.key,
    required this.scope,
    required this.authSession,
  });

  final ShellScope scope;
  final AuthSession authSession;

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: authSession,
      builder: (context, _) {
        switch (authSession.status) {
          case AuthStatus.bootstrapping:
            return const Scaffold(
              body: Center(child: CircularProgressIndicator()),
            );
          case AuthStatus.bootstrapFailed:
            return Scaffold(
              body: SafeArea(
                child: Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          authSession.bootstrapError ??
                              AuthCopy.bootstrapFailed,
                          textAlign: TextAlign.center,
                        ),
                        const SizedBox(height: 16),
                        FilledButton(
                          onPressed: authSession.bootstrap,
                          child: const Text(AuthCopy.bootstrapRetry),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            );
          case AuthStatus.unauthenticated:
            return LoginScreen(authSession: authSession);
          case AuthStatus.mustChangePassword:
            return ForcePasswordChangeScreen(authSession: authSession);
          case AuthStatus.authenticated:
            return ShellHomeScreen(
              configSource: scope.configSource,
              sessionStore: scope.sessionStore,
              authSession: authSession,
              baseUrl: scope.baseUrl,
            );
        }
      },
    );
  }
}
