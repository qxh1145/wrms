import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';
import 'auth_ui.dart';

/// Reusable password-change form shared between Mobile-2 (forced change) and
/// the voluntary change screen launched from Mobile-12 (Profile).
class PasswordChangeForm extends StatefulWidget {
  const PasswordChangeForm({
    super.key,
    required this.authSession,
    required this.isVoluntary,
    required this.onSuccess,
    this.showHint = false,
    this.externalBusy = false,
    this.onSubmittingChanged,
  });

  final AuthSession authSession;
  final bool isVoluntary;
  final VoidCallback onSuccess;
  final bool showHint;
  final bool externalBusy;
  final ValueChanged<bool>? onSubmittingChanged;

  @override
  State<PasswordChangeForm> createState() => _PasswordChangeFormState();
}

class _PasswordChangeFormState extends State<PasswordChangeForm> {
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
  String? _formError;
  Map<String, String> _fieldErrors = const {};

  bool get _busy => _submitting || widget.externalBusy;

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
    widget.onSubmittingChanged?.call(true);

    final failure = await widget.authSession.changePassword(
      currentPassword: current,
      newPassword: next,
      isVoluntary: widget.isVoluntary,
    );

    if (!mounted) {
      return;
    }
    if (failure == null) {
      widget.onSuccess();
      if (mounted) {
        setState(() => _submitting = false);
        widget.onSubmittingChanged?.call(false);
      }
      return;
    }
    setState(() {
      _submitting = false;
      _fieldErrors = failure.fieldErrors;
      _formError = failure.message;
    });
    widget.onSubmittingChanged?.call(false);
  }

  void _clearFieldError(String field) {
    if (_fieldErrors.containsKey(field)) {
      setState(() {
        _fieldErrors = Map.of(_fieldErrors)..remove(field);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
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
              if (widget.showHint) ...[
                const SizedBox(height: 6),
                const Text(
                  AuthCopy.passwordHint,
                  style: TextStyle(
                    color: AuthColors.muted,
                    fontSize: 13,
                    height: 1.35,
                  ),
                ),
              ],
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
          label: _submitting ? AuthCopy.sending : AuthCopy.changePasswordButton,
          onPressed: _busy ? null : _submit,
        ),
      ],
    );
  }
}
