import 'dart:developer' as developer;
import 'dart:io';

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
  bootstrapFailed,
  unauthenticated,
  mustChangePassword,
  authenticated,
}

enum LoginField { username, password }

/// Failed `POST /auth/login`: [message] for the error callout; [invalidFields]
/// is non-empty only for wrong credentials (`UNAUTHENTICATED`).
class LoginFailure {
  const LoginFailure({
    required this.message,
    this.invalidFields = const {},
  });

  final String message;
  final Set<LoginField> invalidFields;
}

/// Failed `POST /me/password`: per-field messages keyed by request field
/// (`currentPassword`, `newPassword`) and/or a form-level [message].
class ChangePasswordFailure {
  const ChangePasswordFailure({
    this.message,
    this.fieldErrors = const {},
  });

  final String? message;
  final Map<String, String> fieldErrors;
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
        _enterBootstrapFailed(AuthCopy.bootstrapNetworkError);
        return;
      }
      // A server fault says nothing about the session, so keep the token and let the user retry.
      if (statusCode != null && statusCode >= 500) {
        _logUnexpected('GET /me failed with $statusCode', error, error.stackTrace);
        _enterBootstrapFailed(AuthCopy.bootstrapFailed);
        return;
      }
      if (statusCode == null) {
        _logUnexpected('GET /me failed without response', error, error.stackTrace);
        _enterBootstrapFailed(AuthCopy.bootstrapFailed);
        return;
      }
      await _clearToLogin();
    } catch (error, stackTrace) {
      _logUnexpected('GET /me response could not be handled', error, stackTrace);
      _enterBootstrapFailed(AuthCopy.bootstrapFailed);
    }
  }

  void _enterBootstrapFailed(String message) {
    _status = AuthStatus.bootstrapFailed;
    _bootstrapError = message;
    _safeNotify();
  }

  /// Login Mobile-1. Returns null on success.
  Future<LoginFailure?> login({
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
        return const LoginFailure(message: AuthCopy.loginFailed);
      }
      final body = LoginResponse.fromJson(data);
      final token = body.token?.trim();
      if (token == null || token.isEmpty) {
        return const LoginFailure(message: AuthCopy.loginFailed);
      }
      await _sessionStore.writeToken(token);
      await _enterAfterMe(body.user.mustChangePassword);
      return null;
    } on DioException catch (error) {
      if (_isNetworkError(error)) {
        return const LoginFailure(message: AuthCopy.offlineAction);
      }
      final body = shellApiErrorOf(error);
      if (body?.rawCode == 'WRONG_PLATFORM') {
        return LoginFailure(
          message: body!.message.isNotEmpty
              ? body.message
              : AuthCopy.wrongPlatformFallback,
        );
      }
      final message = body != null && body.message.isNotEmpty
          ? body.message
          : AuthCopy.loginFailed;
      // Wrong username/password: the server does not say which one, so mark both.
      if (body?.rawCode == 'UNAUTHENTICATED') {
        return LoginFailure(
          message: message,
          invalidFields: const {LoginField.username, LoginField.password},
        );
      }
      return LoginFailure(message: message);
    } catch (error, stackTrace) {
      _logUnexpected('Login response could not be handled', error, stackTrace);
      return const LoginFailure(message: AuthCopy.loginFailed);
    }
  }

  /// Forced password change (Mobile-2). Returns null on success.
  Future<ChangePasswordFailure?> changePassword({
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
        return const ChangePasswordFailure(message: AuthCopy.offlineAction);
      }
      final body = shellApiErrorOf(error);
      final fieldErrors = _fieldMessages(body);
      if (fieldErrors.isNotEmpty) {
        return ChangePasswordFailure(fieldErrors: fieldErrors);
      }
      if (body != null && body.message.isNotEmpty) {
        return ChangePasswordFailure(message: body.message);
      }
      return const ChangePasswordFailure(message: AuthCopy.changePasswordFailed);
    } catch (error, stackTrace) {
      _logUnexpected('Password change could not be handled', error, stackTrace);
      return const ChangePasswordFailure(message: AuthCopy.changePasswordFailed);
    }
  }

  /// Best-effort logout from shell. Returns the offline message only when the
  /// request never reached the server; any other failure still clears locally.
  Future<String?> logout() async {
    final deviceToken = _pushService.backendRegisteredToken;
    var serverUnlinked = false;
    try {
      final payload = <String, dynamic>{};
      if (deviceToken != null && deviceToken.isNotEmpty) {
        payload['deviceToken'] = deviceToken;
      }
      await _dio.post<void>(
        '/api/v1/auth/logout',
        data: payload,
      );
      serverUnlinked = true;
    } on DioException catch (error) {
      if (_isNetworkError(error)) {
        return AuthCopy.offlineAction;
      }
      _logUnexpected('Logout failed; clearing local session', error, error.stackTrace);
    } catch (error, stackTrace) {
      _logUnexpected('Logout failed; clearing local session', error, stackTrace);
    }
    await _clearToLogin(serverUnlinked: serverUnlinked);
    return null;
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

  /// [serverUnlinked] is true only after a successful logout call, which already
  /// removed this device's token on the server.
  Future<void> _clearToLogin({bool serverUnlinked = false}) async {
    await _sessionStore.clear();
    _status = AuthStatus.unauthenticated;
    _bootstrapError = null;
    _safeNotify();
    await _pushService.endSession(serverUnlinked: serverUnlinked);
  }

  void _safeNotify() {
    if (!_disposed) {
      notifyListeners();
    }
  }

  static Map<String, String> _fieldMessages(ApiErrorBody? body) {
    final result = <String, String>{};
    for (final field in body?.fields ?? const <Map<String, dynamic>>[]) {
      final name = field['field']?.toString();
      final message = field['message']?.toString();
      if (name != null && message != null && message.isNotEmpty) {
        result.putIfAbsent(name, () => message);
      }
    }
    return result;
  }

  static bool _isNetworkError(DioException error) {
    return switch (error.type) {
      DioExceptionType.connectionError ||
      DioExceptionType.connectionTimeout ||
      DioExceptionType.receiveTimeout ||
      DioExceptionType.sendTimeout =>
        true,
      DioExceptionType.unknown => error.error is SocketException,
      _ => false,
    };
  }

  static void _logUnexpected(
    String message,
    Object error,
    StackTrace? stackTrace,
  ) {
    developer.log(
      message,
      name: 'wrms.auth',
      error: error,
      stackTrace: stackTrace,
    );
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}
