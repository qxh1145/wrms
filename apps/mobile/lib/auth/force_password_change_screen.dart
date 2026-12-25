import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';
import 'auth_ui.dart';

/// Mobile-2 — forced password change (cannot leave via Back without logout).
class ForcePasswordChangeScreen extends StatefulWidget {
  const ForcePasswordChangeScreen({super.key, required this.authSession});

  final AuthSession authSession;

  @override
  State<ForcePasswordChangeScreen> createState() =>
      _ForcePasswordChangeScreenState();
}

class _ForcePasswordChangeScreenState extends State<ForcePasswordChangeScreen> {
  static const _currentField = 'currentPassword';
  static const _newField = 'newPassword';
  static const _confirmField = 'confirmPassword';

  final _currentController = TextEditingController();
  final _newController = TextEditingController();
  final _confirmController = TextEditingController();

  bool _obscureCurrent = true;
  bool _obscureNew = true;
  bool _obscureConfirm = true;
  bool _submitting = false;
  bool _loggingOut = false;
  String? _formError;
  Map<String, String> _fieldErrors = const {};

  bool get _busy => _submitting || _loggingOut;

  @override
  void dispose() {
    _currentController.dispose();
    _newController.dispose();
    _confirmController.dispose();
    super.dispose();
  }

  Map<String, String> _validate(String current, String next, String confirm) {
    final errors = <String, String>{};
    if (current.isEmpty) {
      errors[_currentField] = AuthCopy.currentPasswordRequired;
    }
    if (next.length < 8 || next == current) {
      errors[_newField] = AuthCopy.passwordRule;
    }
    if (next != confirm) {
      errors[_confirmField] = AuthCopy.passwordMismatch;
    }
    return errors;
  }

  Future<void> _submit() async {
    if (_busy) {
      return;
    }
    final current = _currentController.text;
    final next = _newController.text;
    final confirm = _confirmController.text;

    final errors = _validate(current, next, confirm);
    if (errors.isNotEmpty) {
      setState(() {
        _fieldErrors = errors;
        _formError = null;
      });
      return;
    }

    setState(() {
      _submitting = true;
      _fieldErrors = const {};
      _formError = null;
    });

    final failure = await widget.authSession.changePassword(
      currentPassword: current,
      newPassword: next,
    );

    if (!mounted) {
      return;
    }
    if (failure == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text(AuthCopy.passwordChanged)),
      );
      return;
    }
    setState(() {
      _submitting = false;
      _fieldErrors = failure.fieldErrors;
      _formError = failure.message;
    });
  }

  void _clearFieldError(String field) {
    if (_fieldErrors.containsKey(field)) {
      setState(() {
        _fieldErrors = Map.of(_fieldErrors)..remove(field);
      });
    }
  }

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
          AutofillGroup(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AuthTextField(
                  label: AuthCopy.currentPasswordLabel,
                  controller: _currentController,
                  enabled: !_busy,
                  obscureText: _obscureCurrent,
                  toggleTooltip: AuthCopy.passwordToggle,
                  onToggleObscure: () =>
                      setState(() => _obscureCurrent = !_obscureCurrent),
                  errorText: _fieldErrors[_currentField],
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.password],
                  onChanged: (_) => _clearFieldError(_currentField),
                ),
                const SizedBox(height: 24),
                AuthTextField(
                  label: AuthCopy.newPasswordLabel,
                  controller: _newController,
                  enabled: !_busy,
                  obscureText: _obscureNew,
                  toggleTooltip: AuthCopy.passwordToggle,
                  onToggleObscure: () =>
                      setState(() => _obscureNew = !_obscureNew),
                  errorText: _fieldErrors[_newField],
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.newPassword],
                  onChanged: (_) => _clearFieldError(_newField),
                ),
                const SizedBox(height: 24),
                AuthTextField(
                  label: AuthCopy.confirmPasswordLabel,
                  controller: _confirmController,
                  enabled: !_busy,
                  obscureText: _obscureConfirm,
                  toggleTooltip: AuthCopy.passwordToggle,
                  onToggleObscure: () =>
                      setState(() => _obscureConfirm = !_obscureConfirm),
                  errorText: _fieldErrors[_confirmField],
                  textInputAction: TextInputAction.done,
                  autofillHints: const [AutofillHints.newPassword],
                  onChanged: (_) => _clearFieldError(_confirmField),
                  onSubmitted: (_) => _submit(),
                ),
              ],
            ),
          ),
          if (_formError != null) ...[
            const SizedBox(height: 24),
            AuthCallout(
              icon: Icons.cancel_outlined,
              message: _formError!,
            ),
          ],
          const SizedBox(height: 36),
          AuthPrimaryButton(
            label: _submitting
                ? AuthCopy.sending
                : AuthCopy.changePasswordButton,
            onPressed: _busy ? null : _submit,
          ),
        ],
      ),
    );
  }
}
