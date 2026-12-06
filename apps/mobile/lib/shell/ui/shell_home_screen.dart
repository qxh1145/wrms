import 'package:dio/dio.dart';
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

  String _aboutLoadErrorMessage(Object error) {
    if (error is DioException) {
      final status = error.response?.statusCode;
      if (status == 401) {
        return 'Cần đăng nhập để xem Giới thiệu.';
      }
      if (error.type == DioExceptionType.connectionError ||
          error.type == DioExceptionType.connectionTimeout ||
          error.type == DioExceptionType.receiveTimeout ||
          error.type == DioExceptionType.sendTimeout) {
        return 'Không tải được Giới thiệu. Kiểm tra mạng và thử lại.';
      }
      if (status != null) {
        return 'Không tải được Giới thiệu (mã $status).';
      }
    }
    return 'Không tải được Giới thiệu. Vui lòng thử lại.';
  }

  Future<void> _openAbout(BuildContext context) async {
    try {
      final config = await configSource.load();
      if (!context.mounted) {
        return;
      }
      await Navigator.of(context).push(
        MaterialPageRoute<void>(
          builder: (_) => AboutScreen(config: config),
        ),
      );
    } catch (error) {
      if (!context.mounted) {
        return;
      }
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(_aboutLoadErrorMessage(error))),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('WRMS'),
        actions: [
          IconButton(
            tooltip: 'Giới thiệu',
            onPressed: () => _openAbout(context),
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
