import 'package:material_ui/material_ui.dart';

import 'auth/auth_gate.dart';
import 'auth/auth_session.dart';
import 'shell/app_version.dart';
import 'shell/shell_scope.dart';
import 'shell/ui/force_update_screen.dart';

const Color _kTextColor = Color(0xFF271C14);
const Color _kButtonAccentColor = Color(0xFFB4481F);

OutlineInputBorder _inputBorder({double width = 1, Color color = _kTextColor}) {
  return OutlineInputBorder(
    borderRadius: const BorderRadius.all(Radius.circular(12)),
    borderSide: BorderSide(color: color, width: width),
  );
}

class WrmsApp extends StatefulWidget {
  const WrmsApp({
    super.key,
    required this.scope,
    required this.authSession,
  });

  final ShellScope scope;
  final AuthSession authSession;

  @override
  State<WrmsApp> createState() => _WrmsAppState();
}

class _WrmsAppState extends State<WrmsApp> {
  @override
  void initState() {
    super.initState();
    widget.authSession.bootstrap();
  }

  @override
  Widget build(BuildContext context) {
    return ShellScopeProvider(
      scope: widget.scope,
      child: ListenableBuilder(
        listenable: widget.scope.forceUpdate,
        builder: (context, _) {
          final colorScheme = ColorScheme.fromSeed(
            seedColor: _kButtonAccentColor,
          ).copyWith(
            primary: _kButtonAccentColor,
            onSurface: _kTextColor,
          );
          final textTheme = ThemeData.light(useMaterial3: true)
              .textTheme
              .apply(bodyColor: _kTextColor, displayColor: _kTextColor);
          final primaryButtonStyle = ButtonStyle(
            backgroundColor: WidgetStateProperty.resolveWith((states) {
              if (states.contains(WidgetState.disabled)) {
                return _kButtonAccentColor.withValues(alpha: 0.5);
              }
              return _kButtonAccentColor;
            }),
            foregroundColor: WidgetStateProperty.resolveWith((states) {
              if (states.contains(WidgetState.disabled)) {
                return Colors.white.withValues(alpha: 0.7);
              }
              return Colors.white;
            }),
            side: const WidgetStatePropertyAll(BorderSide.none),
          );
          final secondaryForeground =
              WidgetStateProperty.resolveWith<Color>((states) {
            if (states.contains(WidgetState.disabled)) {
              return _kButtonAccentColor.withValues(alpha: 0.5);
            }
            return _kButtonAccentColor;
          });
          final textButtonStyle = ButtonStyle(
            foregroundColor: secondaryForeground,
          );
          final outlinedButtonStyle = ButtonStyle(
            foregroundColor: secondaryForeground,
            side: WidgetStateProperty.resolveWith((states) {
              if (states.contains(WidgetState.disabled)) {
                return BorderSide(
                  color: _kButtonAccentColor.withValues(alpha: 0.5),
                );
              }
              return const BorderSide(color: _kButtonAccentColor);
            }),
          );

          return MaterialApp(
            title: 'WRMS',
            theme: ThemeData(
              useMaterial3: true,
              colorScheme: colorScheme,
              textTheme: textTheme,
              filledButtonTheme: FilledButtonThemeData(style: primaryButtonStyle),
              elevatedButtonTheme: ElevatedButtonThemeData(style: primaryButtonStyle),
              outlinedButtonTheme:
                  OutlinedButtonThemeData(style: outlinedButtonStyle),
              textButtonTheme: TextButtonThemeData(style: textButtonStyle),
              inputDecorationTheme: InputDecorationTheme(
                labelStyle: const TextStyle(color: _kTextColor),
                floatingLabelStyle: const TextStyle(color: _kTextColor),
                helperStyle: const TextStyle(color: _kTextColor),
                prefixIconColor: _kTextColor,
                suffixIconColor: _kTextColor,
                border: _inputBorder(),
                enabledBorder: _inputBorder(),
                focusedBorder: _inputBorder(width: 1.5),
                disabledBorder: _inputBorder(
                  color: _kTextColor.withValues(alpha: 0.38),
                ),
              ),
            ),
            builder: (context, child) {
              if (widget.scope.forceUpdate.isBlocked) {
                return ForceUpdateScreen(
                  message: widget.scope.forceUpdate.message,
                  installedVersion: appVersion,
                );
              }
              return child ?? const SizedBox.shrink();
            },
            home: AuthGate(
              scope: widget.scope,
              authSession: widget.authSession,
            ),
          );
        },
      ),
    );
  }
}
