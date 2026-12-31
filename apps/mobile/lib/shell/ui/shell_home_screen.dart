import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';

import '../../auth/auth_copy.dart';
import '../../auth/auth_session.dart';
import '../../profile/avatar_picker_port.dart';
import '../../profile/profile_screen.dart';
import '../config/app_config.dart';
import '../session/session_store.dart';
import 'about_screen.dart';

/// Authenticated mobile shell with 4-tab NavigationBar (Story 1.7).
/// First three tabs are placeholders for later feature stories; Logout lives in Profile (Mobile-12).
class ShellHomeScreen extends StatefulWidget {
  const ShellHomeScreen({
    super.key,
    required this.configSource,
    required this.sessionStore,
    this.authSession,
    this.baseUrl,
    this.avatarPicker,
    this.initialIndex = 0,
  });

  final AppConfigSource configSource;
  final SessionStore sessionStore;
  final AuthSession? authSession;
  final String? baseUrl;
  final AvatarPickerPort? avatarPicker;
  final int initialIndex;

  @override
  State<ShellHomeScreen> createState() => _ShellHomeScreenState();
}

class _ShellHomeScreenState extends State<ShellHomeScreen> {
  bool _hasSession = false;
  late int _selectedIndex;

  @override
  void initState() {
    super.initState();
    _selectedIndex = widget.initialIndex.clamp(0, 3);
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

  String _tabTitle(int index) {
    return switch (index) {
      0 => AuthCopy.pendingTab,
      1 => AuthCopy.tasksTab,
      2 => AuthCopy.notificationsTab,
      3 => AuthCopy.profileTitle,
      _ => 'WRMS',
    };
  }

  Widget _buildPlaceholderTab() {
    return const Center(
      child: Padding(
        padding: EdgeInsets.all(24),
        child: Text(
          AuthCopy.placeholderTabMessage,
          textAlign: TextAlign.center,
        ),
      ),
    );
  }

  Widget _buildProfileTab() {
    if (widget.authSession != null) {
      return ProfileScreen(
        authSession: widget.authSession!,
        baseUrl: widget.baseUrl,
        avatarPicker: widget.avatarPicker,
        isActive: _selectedIndex == 3,
      );
    }
    return const Center(
      child: Padding(
        padding: EdgeInsets.all(24),
        child: Text(
          'Chưa đăng nhập.',
          textAlign: TextAlign.center,
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(_tabTitle(_selectedIndex)),
        actions: [
          if (_hasSession)
            IconButton(
              tooltip: 'Giới thiệu',
              onPressed: () => _openAbout(context),
              icon: const Icon(Icons.info_outline),
            ),
        ],
      ),
      body: IndexedStack(
        index: _selectedIndex,
        children: [
          _buildPlaceholderTab(),
          _buildPlaceholderTab(),
          _buildPlaceholderTab(),
          _buildProfileTab(),
        ],
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _selectedIndex,
        onDestinationSelected: (index) {
          setState(() => _selectedIndex = index);
        },
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.inbox_outlined),
            selectedIcon: Icon(Icons.inbox),
            label: AuthCopy.pendingTab,
          ),
          NavigationDestination(
            icon: Icon(Icons.task_alt_outlined),
            selectedIcon: Icon(Icons.task_alt),
            label: AuthCopy.tasksTab,
          ),
          NavigationDestination(
            icon: Icon(Icons.notifications_outlined),
            selectedIcon: Icon(Icons.notifications),
            label: AuthCopy.notificationsTab,
          ),
          NavigationDestination(
            icon: Icon(Icons.person_outline),
            selectedIcon: Icon(Icons.person),
            label: AuthCopy.profileTab,
          ),
        ],
      ),
    );
  }
}
