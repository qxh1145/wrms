import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

import '../app_version.dart';
import '../config/app_config.dart';

/// About / AGPL source link — values from `/config`, never hard-coded (AD-23).
class AboutScreen extends StatelessWidget {
  const AboutScreen({
    super.key,
    required this.config,
    this.clientCommit = kBuildCommit,
    this.onOpenUrl,
  });

  final AppConfig config;
  final String clientCommit;
  final Future<void> Function(Uri uri)? onOpenUrl;

  Future<void> _openSource() async {
    final uri = Uri.parse(config.sourceUrl);
    if (onOpenUrl != null) {
      await onOpenUrl!(uri);
      return;
    }
    await launchUrl(uri, mode: LaunchMode.externalApplication);
  }

  String _clientCommitSubtitle() {
    if (config.commit.isNotEmpty && clientCommit == config.commit) {
      return '$clientCommit (khớp với máy chủ)';
    }
    if (config.commit.isNotEmpty &&
        clientCommit != 'local-dev' &&
        clientCommit != config.commit) {
      return '$clientCommit (lệch với máy chủ)';
    }
    return clientCommit;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Giới thiệu')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          ListTile(
            title: const Text('Mã nguồn (AGPL-3.0)'),
            subtitle: Text(config.sourceUrl),
            onTap: _openSource,
          ),
          ListTile(
            title: const Text('Commit đang chạy'),
            subtitle: Text(config.commit),
          ),
          ListTile(
            title: const Text('Commit bản build ứng dụng'),
            subtitle: Text(_clientCommitSubtitle()),
          ),
        ],
      ),
    );
  }
}
