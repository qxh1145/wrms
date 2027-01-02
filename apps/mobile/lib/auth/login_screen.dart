import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';
import 'auth_ui.dart';

/// Mobile-1 — username/password login.
class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key, required this.authSession});

  final AuthSession authSession;

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _usernameController = TextEditingController();
  final _passwordController = TextEditingController();
  final _usernameFocus = FocusNode();
  final _passwordFocus = FocusNode();

  bool _obscurePassword = true;
  bool _submitting = false;
  String? _errorMessage;
  bool _usernameInvalid = false;
  bool _passwordInvalid = false;

  @override
  void dispose() {
    _usernameController.dispose();
    _passwordController.dispose();
    _usernameFocus.dispose();
    _passwordFocus.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (_submitting) {
      return;
    }
    final username = _usernameController.text.trim();
    final password = _passwordController.text;
    if (username.isEmpty) {
      setState(() {
        _errorMessage = AuthCopy.usernameRequired;
        _usernameInvalid = true;
        _passwordInvalid = false;
      });
      _usernameFocus.requestFocus();
      return;
    }
    if (password.trim().isEmpty) {
      setState(() {
        _errorMessage = AuthCopy.passwordEmpty;
        _usernameInvalid = false;
        _passwordInvalid = true;
      });
      _passwordFocus.requestFocus();
      return;
    }

    setState(() {
      _submitting = true;
      _errorMessage = null;
      _usernameInvalid = false;
      _passwordInvalid = false;
    });

    final failure = await widget.authSession.login(
      username: username,
      password: password,
    );

    if (!mounted) {
      return;
    }
    setState(() {
      _submitting = false;
      if (failure != null && !failure.sessionEnded) {
        _errorMessage = failure.message;
        _usernameInvalid =
            failure.invalidFields.contains(LoginField.username);
        _passwordInvalid =
            failure.invalidFields.contains(LoginField.password);
      }
    });
    if (failure != null && !failure.sessionEnded) {
      if (_usernameInvalid && !_passwordInvalid) {
        _usernameFocus.requestFocus();
      } else {
        _passwordFocus.requestFocus();
      }
    }
  }

  void _clearFieldError() {
    if (_usernameInvalid || _passwordInvalid) {
      setState(() {
        _usernameInvalid = false;
        _passwordInvalid = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return AuthPage(
      title: AuthCopy.loginTitle,
      children: [
        AutofillGroup(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AuthTextField(
                label: AuthCopy.usernameLabel,
                controller: _usernameController,
                focusNode: _usernameFocus,
                enabled: !_submitting,
                hasError: _usernameInvalid,
                textInputAction: TextInputAction.next,
                autofillHints: const [AutofillHints.username],
                onChanged: (_) => _clearFieldError(),
                onSubmitted: (_) => _passwordFocus.requestFocus(),
              ),
              const SizedBox(height: 20),
              AuthTextField(
                label: AuthCopy.passwordLabel,
                controller: _passwordController,
                focusNode: _passwordFocus,
                enabled: !_submitting,
                obscureText: _obscurePassword,
                toggleTooltip: AuthCopy.passwordToggle,
                onToggleObscure: () =>
                    setState(() => _obscurePassword = !_obscurePassword),
                hasError: _passwordInvalid,
                textInputAction: TextInputAction.done,
                autofillHints: const [AutofillHints.password],
                onChanged: (_) => _clearFieldError(),
                onSubmitted: (_) => _submit(),
              ),
            ],
          ),
        ),
        const SizedBox(height: 24),
        if (_errorMessage != null) ...[
          AuthCallout(
            icon: Icons.cancel_outlined,
            message: _errorMessage!,
          ),
          const SizedBox(height: 28),
        ],
        AuthPrimaryButton(
          label: _submitting ? AuthCopy.sending : AuthCopy.loginButton,
          onPressed: _submitting ? null : _submit,
        ),
        const SizedBox(height: 24),
        const Padding(
          padding: EdgeInsets.symmetric(horizontal: 16),
          child: Text(
            AuthCopy.helpAdmin,
            textAlign: TextAlign.center,
            style: TextStyle(
              color: AuthColors.muted,
              fontSize: 14,
              height: 1.5,
            ),
          ),
        ),
      ],
    );
  }
}
