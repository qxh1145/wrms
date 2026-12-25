import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';
import 'auth_ui.dart';
import 'password_change_form.dart';

/// Mobile-2 — forced password change (cannot leave via Back without logout).
class ForcePasswordChangeScreen extends StatefulWidget {
  const ForcePasswordChangeScreen({super.key, required this.authSession});

  final AuthSession authSession;

  @override
  State<ForcePasswordChangeScreen> createState() =>
      _ForcePasswordChangeScreenState();
}

class _ForcePasswordChangeScreenState extends State<ForcePasswordChangeScreen> {
  bool _submitting = false;
  bool _loggingOut = false;

  bool get _busy => _submitting || _loggingOut;

  Future<void> _logout() async {
    if (_busy) {
      return;
    }
    setState(() => _loggingOut = true);
    final error = await widget.authSession.logout();
    if (!mounted) {
      return;
    }
    if (error != null) {
      setState(() => _loggingOut = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error)),
      );
    }
  }

  void _onBackBlocked() {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        const SnackBar(content: Text(AuthCopy.passwordRequired)),
      );
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop) {
          _onBackBlocked();
        }
      },
      child: AuthPage(
        title: AuthCopy.changePasswordTitle,
        titleSize: 20,
        topSpacing: 16,
        titleSpacing: 24,
        children: [
          AuthCallout(
            icon: Icons.warning_amber_rounded,
            message: AuthCopy.passwordRequired,
            isAlert: false,
            fontSize: 16,
            action: TextButton(
              onPressed: _busy ? null : _logout,
              style: TextButton.styleFrom(
                foregroundColor: AuthColors.accent,
                padding: EdgeInsets.zero,
                minimumSize: const Size(0, 32),
                tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                textStyle: const TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.w700,
                ),
              ),
              child: const Text(AuthCopy.logoutButton),
            ),
          ),
          const SizedBox(height: 32),
          PasswordChangeForm(
            authSession: widget.authSession,
            isVoluntary: false,
            externalBusy: _loggingOut,
            onSubmittingChanged: (value) {
              if (mounted) {
                setState(() => _submitting = value);
              }
            },
            onSuccess: () {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text(AuthCopy.passwordChanged)),
              );
            },
          ),
        ],
      ),
    );
  }
}
