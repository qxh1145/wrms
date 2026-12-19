import 'package:material_ui/material_ui.dart';

import 'auth_copy.dart';
import 'auth_session.dart';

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
      setState(() => _errorMessage = 'Vui lòng nhập tên đăng nhập.');
      _usernameFocus.requestFocus();
      return;
    }
    if (password.trim().isEmpty) {
      setState(() => _errorMessage = 'Vui lòng nhập mật khẩu.');
      _passwordFocus.requestFocus();
      return;
    }

    setState(() {
      _submitting = true;
      _errorMessage = null;
    });

    final error = await widget.authSession.login(
      username: username,
      password: password,
    );

    if (!mounted) {
      return;
    }
    setState(() {
      _submitting = false;
      if (error != null) {
        _passwordController.clear();
        _errorMessage = error;
        _passwordFocus.requestFocus();
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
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
            const SizedBox(height: 24),
            if (_errorMessage != null) ...[
              Text(
                _errorMessage!,
                style: TextStyle(color: Theme.of(context).colorScheme.error),
              ),
              const SizedBox(height: 12),
            ],
            TextField(
              controller: _usernameController,
              focusNode: _usernameFocus,
              enabled: !_submitting,
              textInputAction: TextInputAction.next,
              autofillHints: const [AutofillHints.username],
              decoration: const InputDecoration(
                labelText: AuthCopy.usernameLabel,
              ),
              onSubmitted: (_) => _passwordFocus.requestFocus(),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: _passwordController,
              focusNode: _passwordFocus,
              enabled: !_submitting,
              obscureText: _obscurePassword,
              textInputAction: TextInputAction.done,
              autofillHints: const [AutofillHints.password],
              decoration: InputDecoration(
                labelText: AuthCopy.passwordLabel,
                suffixIcon: IconButton(
                  tooltip: AuthCopy.passwordToggle,
                  onPressed: _submitting
                      ? null
                      : () => setState(
                            () => _obscurePassword = !_obscurePassword,
                          ),
                  icon: Icon(
                    _obscurePassword ? Icons.visibility : Icons.visibility_off,
                  ),
                ),
              ),
              onSubmitted: (_) => _submit(),
            ),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: _submitting ? null : _submit,
              child: Text(
                _submitting ? AuthCopy.sending : AuthCopy.loginButton,
              ),
            ),
            const SizedBox(height: 24),
            Text(
              AuthCopy.helpAdmin,
              style: Theme.of(context).textTheme.bodySmall,
            ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
