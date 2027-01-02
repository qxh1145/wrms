import 'package:material_ui/material_ui.dart';

import '../shell/shell_scope.dart';
import '../shell/ui/shell_home_screen.dart';
import 'auth_copy.dart';
import 'auth_session.dart';
import 'force_password_change_screen.dart';
import 'login_screen.dart';

/// Switches between bootstrap, Mobile-1, Mobile-2, and the authenticated shell.
class AuthGate extends StatefulWidget {
  const AuthGate({
    super.key,
    required this.scope,
    required this.authSession,
  });

  final ShellScope scope;
  final AuthSession authSession;

  @override
  State<AuthGate> createState() => _AuthGateState();
}

class _AuthGateState extends State<AuthGate> {
  late AuthStatus _lastStatus;

  @override
  void initState() {
    super.initState();
    _lastStatus = widget.authSession.status;
    widget.authSession.addListener(_onAuthChanged);
  }

  @override
  void didUpdateWidget(covariant AuthGate oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.authSession != widget.authSession) {
      oldWidget.authSession.removeListener(_onAuthChanged);
      widget.authSession.addListener(_onAuthChanged);
      _lastStatus = widget.authSession.status;
    }
  }

  @override
  void dispose() {
    widget.authSession.removeListener(_onAuthChanged);
    super.dispose();
  }

  void _onAuthChanged() {
    final nextStatus = widget.authSession.status;
    final leftAuthenticated = _lastStatus == AuthStatus.authenticated &&
        nextStatus != AuthStatus.authenticated;
    _lastStatus = nextStatus;
    if (leftAuthenticated && mounted) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (!mounted) {
          return;
        }
        Navigator.of(context).popUntil((route) => route.isFirst);
      });
    }
    if (mounted) {
      setState(() {});
    }
  }

  @override
  Widget build(BuildContext context) {
    switch (widget.authSession.status) {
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
                      widget.authSession.bootstrapError ??
                          AuthCopy.bootstrapFailed,
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 16),
                    FilledButton(
                      onPressed: widget.authSession.bootstrap,
                      child: const Text(AuthCopy.bootstrapRetry),
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
      case AuthStatus.unauthenticated:
        return LoginScreen(authSession: widget.authSession);
      case AuthStatus.mustChangePassword:
        return ForcePasswordChangeScreen(authSession: widget.authSession);
      case AuthStatus.authenticated:
        return ShellHomeScreen(
          configSource: widget.scope.configSource,
          sessionStore: widget.scope.sessionStore,
          authSession: widget.authSession,
          baseUrl: widget.scope.baseUrl,
        );
    }
  }
}
