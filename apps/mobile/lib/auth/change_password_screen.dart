import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';
import 'auth_ui.dart';
import 'password_change_form.dart';

/// Voluntary password change screen opened from Profile (Mobile-12).
/// Supports Back navigation, displays [AuthCopy.passwordHint], and keeps the
/// active session on success.
class ChangePasswordScreen extends StatelessWidget {
  const ChangePasswordScreen({super.key, required this.authSession});

  final AuthSession authSession;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AuthColors.background,
      appBar: AppBar(
        title: const Text(AuthCopy.changePasswordTitle),
        backgroundColor: AuthColors.background,
      ),
      body: SafeArea(
        child: Align(
          alignment: Alignment.topCenter,
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 430),
            child: SingleChildScrollView(
              padding: const EdgeInsets.fromLTRB(24, 16, 24, 24),
              child: PasswordChangeForm(
                authSession: authSession,
                isVoluntary: true,
                showHint: true,
                onSuccess: () {
                  Navigator.of(context).pop(true);
                },
              ),
            ),
          ),
        ),
      ),
    );
  }
}
