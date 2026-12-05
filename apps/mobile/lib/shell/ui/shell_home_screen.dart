import 'package:material_ui/material_ui.dart';

import '../config/app_config.dart';
import 'about_screen.dart';

/// Minimal shell home so feature stories only add task screens.
class ShellHomeScreen extends StatelessWidget {
  const ShellHomeScreen({
    super.key,
    required this.configSource,
  });

  final AppConfigSource configSource;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('WRMS'),
        actions: [
          IconButton(
            tooltip: 'Giới thiệu',
            onPressed: () async {
              final config = await configSource.load();
              if (!context.mounted) {
                return;
              }
              await Navigator.of(context).push(
                MaterialPageRoute<void>(
                  builder: (_) => AboutScreen(config: config),
                ),
              );
            },
            icon: const Icon(Icons.info_outline),
          ),
        ],
      ),
      body: const Center(
        child: Text(
          'Vỏ mobile sẵn sàng. Thêm màn hình Nhiệm vụ ở các story sau.',
          textAlign: TextAlign.center,
        ),
      ),
    );
  }
}
