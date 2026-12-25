import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';

import '../../auth/auth_copy.dart';
import '../../auth/auth_session.dart';
import '../config/app_config.dart';
import '../session/session_store.dart';
import 'about_screen.dart';

/// Minimal shell home so feature stories only add task screens.
///
/// About is session-gated at the button only (no full-shell auth guard).
/// Logout lives on this shell until Story 1.7 adds Profile (Mobile-12).
class ShellHomeScreen extends StatefulWidget {
  const ShellHomeScreen({
    super.key,
    required this.configSource,
    required this.sessionStore,
    this.authSession,
  });

  final AppConfigSource configSource;
  final SessionStore sessionStore;
  final AuthSession? authSession;

  @override
  State<ShellHomeScreen> createState() => _ShellHomeScreenState();
}

class _ShellHomeScreenState extends State<ShellHomeScreen> {
  bool _hasSession = false;
  bool _loggingOut = false;

  @override
  void initState() {
    super.initState();
    widget.sessionStore.addListener(_onSessionChanged);
    _refreshSession();
  }

  @override
  void didUpdateWidget(covariant ShellHomeScreen oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.sessionStore != widget.sessionStore) {
      oldWidget.sessionStore.removeListener(_onSessionChanged);
      widget.sessionStore.addListener(_onSessionChanged);
      _refreshSession();
    }
  }

  @override
  void dispose() {
    widget.sessionStore.removeListener(_onSessionChanged);
    super.dispose();
  }

  void _onSessionChanged() {
    _refreshSession();
  }

  Future<void> _refreshSession() async {
    final token = await widget.sessionStore.readToken();
    final hasSession = token != null && token.isNotEmpty;
    if (!mounted || hasSession == _hasSession) {
      return;
    }
    setState(() => _hasSession = hasSession);
  }

  String _aboutLoadErrorMessage(Object error) {
    if (error is DioException) {
      final status = error.response?.statusCode;
      if (status == 401) {
        return 'Không thể tải thông tin phiên. Vui lòng đăng nhập lại.';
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
      final config = await widget.configSource.load();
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

  Future<void> _logout(BuildContext context) async {
    final auth = widget.authSession;
    if (auth == null || _loggingOut) {
      return;
    }
    setState(() => _loggingOut = true);
    final error = await auth.logout();
    if (!context.mounted) {
      return;
    }
    if (error != null) {
      setState(() => _loggingOut = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error)),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('WRMS'),
        actions: [
          if (_hasSession)
            IconButton(
              tooltip: 'Giới thiệu',
              onPressed: () => _openAbout(context),
              icon: const Icon(Icons.info_outline),
            ),
          if (_hasSession && widget.authSession != null)
            TextButton(
              onPressed: _loggingOut ? null : () => _logout(context),
              child: Text(
                _loggingOut ? AuthCopy.sending : AuthCopy.logoutButton,
              ),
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
