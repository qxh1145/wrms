import 'package:material_ui/material_ui.dart';

import 'shell/app_version.dart';
import 'shell/shell_scope.dart';
import 'shell/ui/force_update_screen.dart';
import 'shell/ui/shell_home_screen.dart';

class WrmsApp extends StatelessWidget {
  const WrmsApp({super.key, required this.scope});

  final ShellScope scope;

  @override
  Widget build(BuildContext context) {
    return ShellScopeProvider(
      scope: scope,
      child: ListenableBuilder(
        listenable: scope.forceUpdate,
        builder: (context, _) {
          return MaterialApp(
            title: 'WRMS',
            theme: ThemeData(
              useMaterial3: true,
              colorScheme:
                  ColorScheme.fromSeed(seedColor: const Color(0xFF3B6D11)),
            ),
            builder: (context, child) {
              if (scope.forceUpdate.isBlocked) {
                return ForceUpdateScreen(
                  message: scope.forceUpdate.message,
                  installedVersion: appVersion,
                );
              }
              return child ?? const SizedBox.shrink();
            },
            home: ShellHomeScreen(
              configSource: scope.configSource,
              sessionStore: scope.sessionStore,
            ),
          );
        },
      ),
    );
  }
}
