import 'package:material_ui/material_ui.dart';

/// Palette and building blocks shared by Mobile-1 (login) and Mobile-2
/// (forced password change), following the approved HTML mockups.
abstract final class AuthColors {
  static const background = Color(0xFFFAF6EE);
  static const ink = Color(0xFF1F1915);
  static const muted = Color(0xFF6E5D4F);
  static const accent = Color(0xFFA63A1E);
  static const accentPressed = Color(0xFF8F3119);
  static const fieldFill = Color(0xFFFFFFFF);
  static const fieldBorder = Color(0xFF8C7D6B);
}

/// Scrollable full-height page with the cream background and a centered title.
class AuthPage extends StatelessWidget {
  const AuthPage({
    super.key,
    required this.title,
    required this.children,
    this.titleSize = 22,
    this.topSpacing = 40,
    this.titleSpacing = 36,
  });

  final String title;
  final List<Widget> children;
  final double titleSize;
  final double topSpacing;
  final double titleSpacing;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AuthColors.background,
      body: SafeArea(
        child: Align(
          alignment: Alignment.topCenter,
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 430),
            child: SingleChildScrollView(
              padding: EdgeInsets.fromLTRB(24, topSpacing, 24, 24),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text(
                    title,
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      color: AuthColors.ink,
                      fontSize: titleSize,
                      fontWeight: FontWeight.w700,
                      letterSpacing: -0.2,
                    ),
                  ),
                  SizedBox(height: titleSpacing),
                  ...children,
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

/// Label above a white rounded input; red border and optional message below
/// when [errorText] is set or [hasError] is true.
class AuthTextField extends StatelessWidget {
  const AuthTextField({
    super.key,
    required this.label,
    required this.controller,
    this.focusNode,
    this.enabled = true,
    this.obscureText = false,
    this.onToggleObscure,
    this.toggleTooltip,
    this.hasError = false,
    this.errorText,
    this.textInputAction,
    this.keyboardType,
    this.autofillHints,
    this.onSubmitted,
    this.onChanged,
  });

  final String label;
  final TextEditingController controller;
  final FocusNode? focusNode;
  final bool enabled;
  final bool obscureText;
  final VoidCallback? onToggleObscure;
  final String? toggleTooltip;
  final bool hasError;
  final String? errorText;
  final TextInputAction? textInputAction;
  final TextInputType? keyboardType;
  final Iterable<String>? autofillHints;
  final ValueChanged<String>? onSubmitted;
  final ValueChanged<String>? onChanged;

  bool get _showError => hasError || errorText != null;

  OutlineInputBorder _border(Color color, double width) => OutlineInputBorder(
        borderRadius: const BorderRadius.all(Radius.circular(12)),
        borderSide: BorderSide(color: color, width: width),
      );

  @override
  Widget build(BuildContext context) {
    final idle = _showError
        ? _border(AuthColors.accent, 2)
        : _border(AuthColors.fieldBorder, 1);
    final focused = _border(AuthColors.accent, 2);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Text(
          label,
          style: const TextStyle(
            color: AuthColors.muted,
            fontSize: 14,
            fontWeight: FontWeight.w500,
          ),
        ),
        const SizedBox(height: 8),
        TextField(
          controller: controller,
          focusNode: focusNode,
          enabled: enabled,
          obscureText: obscureText,
          textInputAction: textInputAction,
          keyboardType: keyboardType,
          autofillHints: autofillHints,
          onSubmitted: onSubmitted,
          onChanged: onChanged,
          cursorColor: AuthColors.accent,
          style: const TextStyle(color: AuthColors.ink, fontSize: 16),
          decoration: InputDecoration(
            filled: true,
            fillColor: AuthColors.fieldFill,
            contentPadding:
                const EdgeInsets.symmetric(horizontal: 16, vertical: 15),
            border: idle,
            enabledBorder: idle,
            disabledBorder: idle,
            focusedBorder: focused,
            suffixIcon: onToggleObscure == null
                ? null
                : IconButton(
                    tooltip: toggleTooltip,
                    color: AuthColors.muted,
                    onPressed: enabled ? onToggleObscure : null,
                    icon: Icon(
                      obscureText
                          ? Icons.visibility_outlined
                          : Icons.visibility_off_outlined,
                      size: 20,
                    ),
                  ),
          ),
        ),
        if (errorText != null) ...[
          const SizedBox(height: 6),
          Text(
            errorText!,
            style: const TextStyle(
              color: AuthColors.accent,
              fontSize: 13,
              height: 1.35,
            ),
          ),
        ],
      ],
    );
  }
}

/// Inline notice with a vertical accent bar on the left (error or warning).
class AuthCallout extends StatelessWidget {
  const AuthCallout({
    super.key,
    required this.icon,
    required this.message,
    this.action,
    this.isAlert = true,
    this.fontSize = 15,
  });

  final IconData icon;
  final String message;
  final Widget? action;
  final bool isAlert;
  final double fontSize;

  @override
  Widget build(BuildContext context) {
    final body = IntrinsicHeight(
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Container(
            width: 3,
            decoration: const BoxDecoration(
              color: AuthColors.accent,
              borderRadius: BorderRadius.all(Radius.circular(2)),
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.symmetric(vertical: 4),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Padding(
                        padding: const EdgeInsets.only(top: 1),
                        child: Icon(icon, size: 21, color: AuthColors.accent),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: Text(
                          message,
                          style: TextStyle(
                            color: AuthColors.ink,
                            fontSize: fontSize,
                            height: 1.35,
                          ),
                        ),
                      ),
                    ],
                  ),
                  if (action != null)
                    Padding(
                      padding: const EdgeInsets.only(left: 31, top: 6),
                      child: action,
                    ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
    return Semantics(liveRegion: isAlert, container: true, child: body);
  }
}

/// Full-width primary action (terracotta, 12px radius).
class AuthPrimaryButton extends StatelessWidget {
  const AuthPrimaryButton({
    super.key,
    required this.label,
    required this.onPressed,
  });

  final String label;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 52,
      child: FilledButton(
        onPressed: onPressed,
        style: ButtonStyle(
          shape: const WidgetStatePropertyAll(
            RoundedRectangleBorder(
              borderRadius: BorderRadius.all(Radius.circular(12)),
            ),
          ),
          backgroundColor: WidgetStateProperty.resolveWith((states) {
            if (states.contains(WidgetState.disabled)) {
              return AuthColors.accent.withValues(alpha: 0.5);
            }
            if (states.contains(WidgetState.pressed)) {
              return AuthColors.accentPressed;
            }
            return AuthColors.accent;
          }),
          foregroundColor: const WidgetStatePropertyAll(Colors.white),
          textStyle: const WidgetStatePropertyAll(
            TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
          ),
        ),
        child: Text(label),
      ),
    );
  }
}
