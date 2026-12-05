import 'package:material_ui/material_ui.dart';

/// Full-screen blocker when backend returns 426 APP_VERSION_TOO_OLD.
class ForceUpdateScreen extends StatelessWidget {
  const ForceUpdateScreen({
    super.key,
    this.message,
    this.installedVersion,
  });

  final String? message;
  final String? installedVersion;

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      child: Scaffold(
        body: SafeArea(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                const SizedBox(height: 48),
                Text(
                  'Cần cập nhật ứng dụng',
                  style: Theme.of(context).textTheme.headlineSmall,
                ),
                const SizedBox(height: 16),
                Text(
                  message ??
                      'Phiên bản ứng dụng đã cũ. Vui lòng cập nhật.',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
                if (installedVersion != null) ...[
                  const SizedBox(height: 12),
                  Text(
                    'Phiên bản đang cài: $installedVersion',
                    style: Theme.of(context).textTheme.bodyMedium,
                  ),
                ],
                const Spacer(),
                Text(
                  'Rời hiện trường nếu đang xử lý chất thải nguy hại.',
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
