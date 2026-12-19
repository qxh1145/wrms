import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';

/// Mobile-2 — forced password change (cannot leave via Back without logout).
class ForcePasswordChangeScreen extends StatefulWidget {
  const ForcePasswordChangeScreen({super.key, required this.authSession});

  final AuthSession authSession;

  @override
  State<ForcePasswordChangeScreen> createState() =>
      _ForcePasswordChangeScreenState();
}

class _ForcePasswordChangeScreenState extends State<ForcePasswordChangeScreen> {
  final _currentController = TextEditingController();
  final _newController = TextEditingController();
  final _confirmController = TextEditingController();

  bool _obscureCurrent = true;
  bool _obscureNew = true;
  bool _obscureConfirm = true;
  bool _submitting = false;
  bool _loggingOut = false;
  String? _errorMessage;
  String? _backHint;

  @override
  void dispose() {
    _currentController.dispose();
    _newController.dispose();
    _confirmController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (_submitting || _loggingOut) {
      return;
    }
    final current = _currentController.text;
    final next = _newController.text;
    final confirm = _confirmController.text;

    if (next.length < 8 || next == current) {
      setState(() => _errorMessage = AuthCopy.passwordRule);
      return;
    }
    if (next != confirm) {
      setState(() => _errorMessage = AuthCopy.passwordMismatch);
      return;
    }

    setState(() {
      _submitting = true;
      _errorMessage = null;
      _backHint = null;
    });

    final error = await widget.authSession.changePassword(
      currentPassword: current,
      newPassword: next,
    );

    if (!mounted) {
      return;
    }
    if (error == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text(AuthCopy.passwordChanged)),
      );
      return;
    }
    setState(() {
      _submitting = false;
      _errorMessage = error;
    });
  }

  Future<void> _logout() async {
    if (_loggingOut || _submitting) {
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

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) {
        if (didPop) {
          return;
        }
        setState(() => _backHint = AuthCopy.passwordRequired);
      },
      child: Scaffold(
        body: SafeArea(
          child: Center(
            child: SingleChildScrollView(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 32),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
              Text(
                AuthCopy.loginTitle,
                style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
              ),
              const SizedBox(height: 8),
              Text(
                AuthCopy.changePasswordButton,
                style: Theme.of(context).textTheme.titleMedium,
              ),
              const SizedBox(height: 16),
              if (_backHint != null) ...[
                Text(_backHint!),
                TextButton(
                  onPressed: _loggingOut ? null : _logout,
                  child: const Text(AuthCopy.logoutButton),
                ),
                const SizedBox(height: 12),
              ],
              if (_errorMessage != null) ...[
                Text(
                  _errorMessage!,
                  style: TextStyle(color: Theme.of(context).colorScheme.error),
                ),
                const SizedBox(height: 12),
              ],
              AutofillGroup(
                child: Column(
                  children: [
                    TextField(
                      controller: _currentController,
                      enabled: !_submitting && !_loggingOut,
                      obscureText: _obscureCurrent,
                      autofillHints: const [AutofillHints.password],
                      decoration: InputDecoration(
                        labelText: AuthCopy.currentPasswordLabel,
                        suffixIcon: IconButton(
                          tooltip: AuthCopy.passwordToggle,
                          onPressed: () => setState(
                            () => _obscureCurrent = !_obscureCurrent,
                          ),
                          icon: Icon(
                            _obscureCurrent
                                ? Icons.visibility
                                : Icons.visibility_off,
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    TextField(
                      controller: _newController,
                      enabled: !_submitting && !_loggingOut,
                      obscureText: _obscureNew,
                      autofillHints: const [AutofillHints.newPassword],
                      decoration: InputDecoration(
                        labelText: AuthCopy.newPasswordLabel,
                        helperText: AuthCopy.passwordHint,
                        suffixIcon: IconButton(
                          tooltip: AuthCopy.passwordToggle,
                          onPressed: () =>
                              setState(() => _obscureNew = !_obscureNew),
                          icon: Icon(
                            _obscureNew
                                ? Icons.visibility
                                : Icons.visibility_off,
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    TextField(
                      controller: _confirmController,
                      enabled: !_submitting && !_loggingOut,
                      obscureText: _obscureConfirm,
                      autofillHints: const [AutofillHints.newPassword],
                      decoration: InputDecoration(
                        labelText: AuthCopy.confirmPasswordLabel,
                        suffixIcon: IconButton(
                          tooltip: AuthCopy.passwordToggle,
                          onPressed: () => setState(
                            () => _obscureConfirm = !_obscureConfirm,
                          ),
                          icon: Icon(
                            _obscureConfirm
                                ? Icons.visibility
                                : Icons.visibility_off,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 24),
              FilledButton(
                onPressed: (_submitting || _loggingOut) ? null : _submit,
                child: Text(
                  _submitting ? AuthCopy.sending : AuthCopy.changePasswordButton,
                ),
              ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
