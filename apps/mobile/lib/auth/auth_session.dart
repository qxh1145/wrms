import 'dart:async';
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

/// Authenticated account profile mapped from generated [MeResponse] (Story 1.7).
class MeProfile {
  const MeProfile({
    required this.id,
    required this.username,
    required this.fullName,
    required this.role,
    required this.mustChangePassword,
    this.unitId,
    this.unitCode,
    this.unitName,
    this.position,
    this.yearOfBirth,
    this.phone,
    this.email,
    this.avatarUrl,
  });

  factory MeProfile.fromJson(Map<String, dynamic> json) {
    final base = MeResponse.fromJson(json);
    return MeProfile(
      id: base.id,
      username: base.username,
      fullName: base.fullName,
      role: base.role,
      mustChangePassword: base.mustChangePassword,
      unitId: base.unitId,
      unitCode: base.unitCode,
      unitName: base.unitName,
      position: base.position,
      yearOfBirth: base.yearOfBirth,
      phone: base.phone,
      email: base.email,
      avatarUrl: base.avatarUrl,
    );
  }

  final String id;
  final String? username;
  final String? fullName;
  final Role role;
  final bool mustChangePassword;
  final String? unitId;
  final String? unitCode;
  final String? unitName;
  final String? position;
  final int? yearOfBirth;
  final String? phone;
  final String? email;
  final String? avatarUrl;

  MeProfile copyWith({bool? mustChangePassword}) {
    return MeProfile(
      id: id,
      username: username,
      fullName: fullName,
      role: role,
      mustChangePassword: mustChangePassword ?? this.mustChangePassword,
      unitId: unitId,
      unitCode: unitCode,
      unitName: unitName,
      position: position,
      yearOfBirth: yearOfBirth,
      phone: phone,
      email: email,
      avatarUrl: avatarUrl,
    );
  }
}

/// Failed `POST /auth/login`: [message] for the error callout; [invalidFields]
/// is non-empty only for wrong credentials (`UNAUTHENTICATED`).
/// When [sessionEnded] is true, the session changed mid-request so callers
/// must neither treat the login as successful nor show an error callout.
class LoginFailure {
  const LoginFailure({
    required this.message,
    this.invalidFields = const {},
    this.sessionEnded = false,
  });

  const LoginFailure.sessionEnded()
      : message = AuthCopy.loginFailed,
        invalidFields = const {},
        sessionEnded = true;

  final String message;
  final Set<LoginField> invalidFields;
  final bool sessionEnded;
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

/// Failed `PATCH /me` or `/me/avatar`: per-field validation errors and/or form [message].
/// When [sessionEnded] is true, the active session changed or returned 401 before
/// the operation completed, so callers must not report success or show a form error.
class ProfileFailure {
  const ProfileFailure({
    this.message,
    this.fieldErrors = const {},
    this.sessionEnded = false,
  });

  const ProfileFailure.sessionEnded()
      : message = null,
        fieldErrors = const {},
        sessionEnded = true;

  final String? message;
  final Map<String, String> fieldErrors;
  final bool sessionEnded;
}

/// Owns mobile auth bootstrap, login, profile updates, avatar upload/delete,
/// forced/voluntary password change, logout, and 401 reset.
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
  MeProfile? _me;
  int _sessionEpoch = 0;
  int _profileVersion = 0;
  bool _handlingUnauthenticated = false;
  bool _disposed = false;
  Future<void>? _bootstrapInFlight;
  Future<void> _tokenMutationTail = Future<void>.value();

  AuthStatus get status => _status;
  String? get bootstrapError => _bootstrapError;
  MeProfile? get me => _me;
  int get profileVersion => _profileVersion;
  PushService get pushService => _pushService;

  Dio get _dio => _api.dio;

  @visibleForTesting
  void debugMarkAuthenticated({MeProfile? me}) {
    _status = AuthStatus.authenticated;
    if (me != null) {
      _me = me;
    }
  }

  Future<void> bootstrap() {
    return _bootstrapInFlight ??= _bootstrapOnce().whenComplete(() {
      _bootstrapInFlight = null;
    });
  }

  Future<void> _bootstrapOnce() async {
    final epoch = ++_sessionEpoch;
    _status = AuthStatus.bootstrapping;
    _bootstrapError = null;
    _safeNotify();

    final token = await _sessionStore.readToken();
    if (epoch != _sessionEpoch) {
      return;
    }
    if (token == null || token.isEmpty) {
      _me = null;
      _status = AuthStatus.unauthenticated;
      _safeNotify();
      return;
    }

    try {
      final response = await _dio.get<Map<String, dynamic>>(
        '/api/v1/me',
        options: Options(extra: const {'skipUnauthenticated': true}),
      );
      if (epoch != _sessionEpoch) {
        return;
      }
      final data = response.data;
      if (data == null) {
        await _clearToLogin();
        return;
      }
      final profile = MeProfile.fromJson(data);
      _me = profile;
      await _enterAfterMe(profile.mustChangePassword);
    } on DioException catch (error) {
      if (epoch != _sessionEpoch) {
        return;
      }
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
    final epoch = _sessionEpoch;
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
      final rawUser = data['user'];
      final profile = rawUser is Map<String, dynamic>
          ? MeProfile.fromJson(rawUser)
          : MeProfile(
              id: body.user.id,
              username: body.user.username,
              fullName: body.user.fullName,
              role: body.user.role,
              mustChangePassword: body.user.mustChangePassword,
            );
      if (epoch != _sessionEpoch) {
        return const LoginFailure.sessionEnded();
      }
      final loginEpoch = ++_sessionEpoch;
      final wroteToken = await _serializeTokenOp(() async {
        if (loginEpoch != _sessionEpoch) {
          return false;
        }
        await _sessionStore.writeToken(token);
        if (loginEpoch != _sessionEpoch) {
          await _sessionStore.clear();
          return false;
        }
        return true;
      });
      if (!wroteToken || loginEpoch != _sessionEpoch) {
        return const LoginFailure.sessionEnded();
      }
      _me = profile;
      await _enterAfterMe(profile.mustChangePassword);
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

  /// Refreshes the cached profile from `GET /api/v1/me`.
  Future<MeProfile?> refreshProfile() async {
    final epoch = _sessionEpoch;
    final profileVersion = _profileVersion;
    try {
      final response = await _dio.get<Map<String, dynamic>>('/api/v1/me');
      final data = response.data;
      if (data == null ||
          epoch != _sessionEpoch ||
          profileVersion != _profileVersion) {
        return null;
      }
      final profile = MeProfile.fromJson(data);
      _me = profile;
      _safeNotify();
      return profile;
    } catch (error, stackTrace) {
      _logUnexpected('Refresh /me failed', error, stackTrace);
      return null;
    }
  }

  /// Self-service profile update (`PATCH /api/v1/me`). Returns null on success.
  /// Fields are only included in the JSON body when their matching `include*`
  /// flag is true so untouched fields never overwrite newer server data.
  Future<ProfileFailure?> updateProfile({
    bool includeFullName = false,
    String? fullName,
    bool includeYearOfBirth = false,
    int? yearOfBirth,
    bool includePhone = false,
    String? phone,
    bool includeEmail = false,
    String? email,
  }) async {
    final epoch = _sessionEpoch;
    final payload = <String, dynamic>{};
    if (includeFullName) {
      payload['fullName'] = fullName;
    }
    if (includeYearOfBirth) {
      payload['yearOfBirth'] = yearOfBirth;
    }
    if (includePhone) {
      payload['phone'] = phone;
    }
    if (includeEmail) {
      payload['email'] = email;
    }
    try {
      final response = await _dio.patch<Map<String, dynamic>>(
        '/api/v1/me',
        data: payload,
      );
      if (epoch != _sessionEpoch) {
        return const ProfileFailure.sessionEnded();
      }
      final data = response.data;
      if (data == null) {
        return const ProfileFailure(message: AuthCopy.profileUpdateFailed);
      }
      final profile = MeProfile.fromJson(data);
      _profileVersion++;
      _me = profile;
      _safeNotify();
      return null;
    } on DioException catch (error) {
      if (epoch != _sessionEpoch || error.response?.statusCode == 401) {
        return const ProfileFailure.sessionEnded();
      }
      return _profileFailureFromDio(error, AuthCopy.profileUpdateFailed);
    } catch (error, stackTrace) {
      _logUnexpected('Profile update could not be handled', error, stackTrace);
      return const ProfileFailure(message: AuthCopy.profileUpdateFailed);
    }
  }

  /// Uploads a new avatar image (`POST /api/v1/me/avatar`). Returns null on success.
  Future<ProfileFailure?> uploadAvatar({
    required String filePath,
    String? fileName,
  }) async {
    final epoch = _sessionEpoch;
    try {
      final form = FormData.fromMap({
        'file': await MultipartFile.fromFile(
          filePath,
          filename: (fileName != null && fileName.trim().isNotEmpty)
              ? fileName
              : 'avatar.jpg',
        ),
      });
      final response = await _dio.post<Map<String, dynamic>>(
        '/api/v1/me/avatar',
        data: form,
        options: Options(contentType: 'multipart/form-data'),
      );
      if (epoch != _sessionEpoch) {
        return const ProfileFailure.sessionEnded();
      }
      final data = response.data;
      if (data == null) {
        return const ProfileFailure(message: AuthCopy.avatarUpdateFailed);
      }
      final profile = MeProfile.fromJson(data);
      _profileVersion++;
      _me = profile;
      _safeNotify();
      return null;
    } on DioException catch (error) {
      if (epoch != _sessionEpoch || error.response?.statusCode == 401) {
        return const ProfileFailure.sessionEnded();
      }
      return _profileFailureFromDio(error, AuthCopy.avatarUpdateFailed);
    } catch (error, stackTrace) {
      _logUnexpected('Avatar upload could not be handled', error, stackTrace);
      return const ProfileFailure(message: AuthCopy.avatarUpdateFailed);
    }
  }

  /// Removes the current avatar (`DELETE /api/v1/me/avatar`). Returns null on success.
  Future<ProfileFailure?> deleteAvatar() async {
    final epoch = _sessionEpoch;
    try {
      final response = await _dio.delete<Map<String, dynamic>>(
        '/api/v1/me/avatar',
      );
      if (epoch != _sessionEpoch) {
        return const ProfileFailure.sessionEnded();
      }
      final data = response.data;
      if (data == null) {
        return const ProfileFailure(message: AuthCopy.avatarUpdateFailed);
      }
      final profile = MeProfile.fromJson(data);
      _profileVersion++;
      _me = profile;
      _safeNotify();
      return null;
    } on DioException catch (error) {
      if (epoch != _sessionEpoch || error.response?.statusCode == 401) {
        return const ProfileFailure.sessionEnded();
      }
      return _profileFailureFromDio(error, AuthCopy.avatarUpdateFailed);
    } catch (error, stackTrace) {
      _logUnexpected('Avatar delete could not be handled', error, stackTrace);
      return const ProfileFailure(message: AuthCopy.avatarUpdateFailed);
    }
  }

  /// Password change (`POST /api/v1/me/password`).
  /// When [isVoluntary] is false (forced Mobile-2 flow), transitions to authenticated
  /// and syncs FCM. When [isVoluntary] is true (from Profile), preserves the current
  /// session and gate state without re-syncing push.
  Future<ChangePasswordFailure?> changePassword({
    required String currentPassword,
    required String newPassword,
    bool isVoluntary = false,
  }) async {
    try {
      await _dio.post<void>(
        '/api/v1/me/password',
        data: <String, dynamic>{
          'currentPassword': currentPassword,
          'newPassword': newPassword,
        },
      );
      if (!isVoluntary) {
        final current = _me;
        if (current != null && current.mustChangePassword) {
          _me = current.copyWith(mustChangePassword: false);
        }
        await _enterAuthenticated(syncPush: true);
      }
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
    _sessionEpoch++;
    _handlingUnauthenticated = true;
    Future<void>(() async {
      try {
        await _clearToLogin();
      } finally {
        _handlingUnauthenticated = false;
      }
    });
  }

  ProfileFailure _profileFailureFromDio(DioException error, String fallback) {
    if (_isNetworkError(error)) {
      return const ProfileFailure(message: AuthCopy.offlineAction);
    }
    final body = shellApiErrorOf(error);
    final fieldErrors = _fieldMessages(body);
    if (fieldErrors.isNotEmpty) {
      return ProfileFailure(fieldErrors: fieldErrors);
    }
    if (body != null && body.message.isNotEmpty) {
      return ProfileFailure(message: body.message);
    }
    return ProfileFailure(message: fallback);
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
    final clearEpoch = ++_sessionEpoch;
    await _serializeTokenOp(_sessionStore.clear);
    if (clearEpoch != _sessionEpoch) {
      return;
    }
    _me = null;
    _status = AuthStatus.unauthenticated;
    _bootstrapError = null;
    _safeNotify();
    await _pushService.endSession(serverUnlinked: serverUnlinked);
  }

  /// Serializes token writes and clears so a cancelled login's write cannot
  /// outlive a later clear, and its compensating clear cannot wipe a newer login.
  Future<T> _serializeTokenOp<T>(Future<T> Function() action) {
    final completer = Completer<T>();
    _tokenMutationTail = _tokenMutationTail.then((_) async {
      try {
        completer.complete(await action());
      } catch (error, stackTrace) {
        completer.completeError(error, stackTrace);
      }
    });
    return completer.future;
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
