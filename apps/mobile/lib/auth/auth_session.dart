import 'package:cfrms_api/cfrms_api.dart';
import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';

import '../shell/http/api_error_body.dart';
import '../shell/http/shell_api.dart';
import '../shell/push/push_service.dart';
import '../shell/session/session_store.dart';
import 'auth_copy.dart';

enum AuthStatus {
  bootstrapping,
  bootstrapNetworkError,
  unauthenticated,
  mustChangePassword,
  authenticated,
}

/// Owns mobile auth bootstrap, login, forced password change, logout, and 401 reset.
class AuthSession extends ChangeNotifier {
  AuthSession({
    required SessionStore sessionStore,
    required ShellApi api,
    required PushService pushService,
  })  : _sessionStore = sessionStore,
        _api = api,
        _pushService = pushService;

  final SessionStore _sessionStore;
  final ShellApi _api;
  final PushService _pushService;

  AuthStatus _status = AuthStatus.bootstrapping;
  String? _bootstrapError;
  bool _handlingUnauthenticated = false;
  bool _disposed = false;
  Future<void>? _bootstrapInFlight;

  AuthStatus get status => _status;
  String? get bootstrapError => _bootstrapError;
  PushService get pushService => _pushService;

  Dio get _dio => _api.dio;

  @visibleForTesting
  void debugMarkAuthenticated() {
    _status = AuthStatus.authenticated;
  }

  Future<void> bootstrap() {
    return _bootstrapInFlight ??= _bootstrapOnce().whenComplete(() {
      _bootstrapInFlight = null;
    });
  }

  Future<void> _bootstrapOnce() async {
    _status = AuthStatus.bootstrapping;
    _bootstrapError = null;
    _safeNotify();

    final token = await _sessionStore.readToken();
    if (token == null || token.isEmpty) {
      _status = AuthStatus.unauthenticated;
      _safeNotify();
      return;
    }

    try {
      final response = await _dio.get<Map<String, dynamic>>(
        '/api/v1/me',
        options: Options(extra: const {'skipUnauthenticated': true}),
      );
      final data = response.data;
      if (data == null) {
        await _clearToLogin();
        return;
      }
      final me = MeResponse.fromJson(data);
      await _enterAfterMe(me.mustChangePassword);
    } on DioException catch (error) {
      final statusCode = error.response?.statusCode;
      final body = shellApiErrorOf(error);
      if (statusCode == 401) {
        await _clearToLogin();
        return;
      }
      if (statusCode == 403 && body?.rawCode == 'PASSWORD_CHANGE_REQUIRED') {
        _status = AuthStatus.mustChangePassword;
        _safeNotify();
        return;
      }
      // Keep token on network errors and force-update (426); shell handles 426 overlay.
      if (statusCode == 426 || _isNetworkError(error)) {
        _status = AuthStatus.bootstrapNetworkError;
        _bootstrapError = AuthCopy.bootstrapNetworkError;
        _safeNotify();
        return;
      }
      await _clearToLogin();
    } catch (_) {
      _status = AuthStatus.bootstrapNetworkError;
      _bootstrapError = AuthCopy.bootstrapNetworkError;
      _safeNotify();
    }
  }

  /// Login Mobile-1. Returns an error message to show, or null on success.
  Future<String?> login({
    required String username,
    required String password,
  }) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        '/api/v1/auth/login',
        data: <String, dynamic>{
          'username': username,
          'password': password,
        },
        options: Options(extra: const {'skipUnauthenticated': true}),
      );
      final data = response.data;
      if (data == null) {
        return 'Đăng nhập không thành công. Vui lòng thử lại.';
      }
      final body = LoginResponse.fromJson(data);
      final token = body.token?.trim();
      if (token == null || token.isEmpty) {
        return 'Đăng nhập không thành công. Vui lòng thử lại.';
      }
      await _sessionStore.writeToken(token);
      await _enterAfterMe(body.mustChangePassword);
      return null;
    } on DioException catch (error) {
      if (_isNetworkError(error)) {
        return AuthCopy.offlineAction;
      }
      final body = shellApiErrorOf(error);
      if (body?.rawCode == 'WRONG_PLATFORM') {
        return body!.message.isNotEmpty
            ? body.message
            : AuthCopy.wrongPlatformFallback;
      }
      if (body != null && body.message.isNotEmpty) {
        return body.message;
      }
      return 'Đăng nhập không thành công. Vui lòng thử lại.';
    } catch (_) {
      return 'Đăng nhập không thành công. Vui lòng thử lại.';
    }
  }

  /// Forced password change (Mobile-2). Returns error message or null.
  Future<String?> changePassword({
    required String currentPassword,
    required String newPassword,
  }) async {
    try {
      await _dio.post<void>(
        '/api/v1/me/password',
        data: <String, dynamic>{
          'currentPassword': currentPassword,
          'newPassword': newPassword,
        },
      );
      await _enterAuthenticated(syncPush: true);
      return null;
    } on DioException catch (error) {
      if (_isNetworkError(error)) {
        return AuthCopy.offlineAction;
      }
      final body = shellApiErrorOf(error);
      final fieldMessage = _firstFieldMessage(body);
      if (fieldMessage != null) {
        return fieldMessage;
      }
      if (body != null && body.message.isNotEmpty) {
        return body.message;
      }
      return 'Đổi mật khẩu không thành công. Vui lòng thử lại.';
    } catch (_) {
      return 'Đổi mật khẩu không thành công. Vui lòng thử lại.';
    }
  }

  /// Logout from shell. Returns offline/error message when local session must stay.
  Future<String?> logout() async {
    final deviceToken = _pushService.lastToken;
    try {
      final payload = <String, dynamic>{};
      if (deviceToken != null && deviceToken.isNotEmpty) {
        payload['deviceToken'] = deviceToken;
      }
      await _dio.post<void>(
        '/api/v1/auth/logout',
        data: payload,
      );
      await _clearToLogin();
      return null;
    } on DioException catch (error) {
      if (_isNetworkError(error)) {
        return AuthCopy.offlineAction;
      }
      final body = shellApiErrorOf(error);
      if (body != null && body.message.isNotEmpty) {
        return body.message;
      }
      return 'Đăng xuất không thành công. Vui lòng thử lại.';
    } catch (_) {
      return 'Đăng xuất không thành công. Vui lòng thử lại.';
    }
  }

  void onUnauthenticated() {
    if (_handlingUnauthenticated || _disposed) {
      return;
    }
    _handlingUnauthenticated = true;
    Future<void>(() async {
      try {
        await _clearToLogin();
      } finally {
        _handlingUnauthenticated = false;
      }
    });
  }

  Future<void> _enterAfterMe(bool mustChangePassword) async {
    if (mustChangePassword) {
      _status = AuthStatus.mustChangePassword;
      _safeNotify();
      return;
    }
    await _enterAuthenticated(syncPush: true);
  }

  Future<void> _enterAuthenticated({required bool syncPush}) async {
    _status = AuthStatus.authenticated;
    _safeNotify();
    if (syncPush) {
      try {
        await _pushService.syncTokenAfterSession();
      } catch (_) {
        // Device token registration is best-effort after the password gate.
      }
    }
  }

  Future<void> _clearToLogin() async {
    await _sessionStore.clear();
    _status = AuthStatus.unauthenticated;
    _bootstrapError = null;
    _safeNotify();
  }

  void _safeNotify() {
    if (!_disposed) {
      notifyListeners();
    }
  }

  static String? _firstFieldMessage(ApiErrorBody? body) {
    final fields = body?.fields;
    if (fields == null) {
      return null;
    }
    for (final field in fields) {
      final message = field['message']?.toString();
      if (message != null && message.isNotEmpty) {
        return message;
      }
    }
    return null;
  }

  static bool _isNetworkError(DioException error) {
    return error.type == DioExceptionType.connectionError ||
        error.type == DioExceptionType.connectionTimeout ||
        error.type == DioExceptionType.receiveTimeout ||
        error.type == DioExceptionType.sendTimeout ||
        (error.type == DioExceptionType.unknown && error.response == null);
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}
