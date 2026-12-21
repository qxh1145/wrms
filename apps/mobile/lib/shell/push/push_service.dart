import 'dart:async';
import 'dart:developer' as developer;

import 'device_token_registrar.dart';
import 'notification_router.dart';
import 'push_message.dart';

/// Abstraction over FCM so tests and the default build run without Firebase config.
abstract class PushTokenSource {
  Future<String?> getToken();

  /// New tokens issued by FCM after the initial [getToken].
  Stream<String> get onTokenRefresh;

  /// Invalidates the current token so a stale backend link stops receiving pushes.
  Future<void> deleteToken();
}

/// Default token source (USE_REAL_FCM off) and test double.
class FakePushTokenSource implements PushTokenSource {
  FakePushTokenSource([this.token = 'fake-fcm-token']);

  String? token;
  int deleteCount = 0;
  final StreamController<String> _refresh = StreamController<String>.broadcast();

  @override
  Future<String?> getToken() async => token;

  @override
  Stream<String> get onTokenRefresh => _refresh.stream;

  @override
  Future<void> deleteToken() async {
    deleteCount++;
    token = null;
  }

  /// Simulates FCM rotating the token.
  void emitRefresh(String newToken) {
    token = newToken;
    _refresh.add(newToken);
  }
}

/// Coordinates token registration and inbound push dedupe.
class PushService {
  PushService({
    required PushTokenSource tokenSource,
    required DeviceTokenRegistrar registrar,
    required NotificationRouter router,
  })  : _tokenSource = tokenSource,
        _registrar = registrar,
        _router = router;

  final PushTokenSource _tokenSource;
  final DeviceTokenRegistrar _registrar;
  final NotificationRouter _router;

  String? lastToken;

  /// Token the backend currently holds for this device; null when nothing was
  /// registered remotely (fake registrar, or after the session ended).
  String? backendRegisteredToken;

  bool _sessionActive = false;
  StreamSubscription<String>? _refreshSubscription;

  /// Call once a session exists (Story 0.14 AC / Story 1.6 owns login timing).
  Future<void> syncTokenAfterSession() async {
    _sessionActive = true;
    _refreshSubscription ??= _tokenSource.onTokenRefresh.listen(
      _onTokenRefreshed,
      onError: (Object error, StackTrace stackTrace) =>
          _log('FCM token refresh stream failed', error, stackTrace),
    );
    final token = await _tokenSource.getToken();
    await _register(token);
  }

  /// Call when the local session is cleared. Refreshed tokens are no longer sent;
  /// when the server did not confirm unlinking (401, failed logout) the FCM token is
  /// deleted so the old account stops receiving pushes on this device.
  Future<void> endSession({required bool serverUnlinked}) async {
    _sessionActive = false;
    backendRegisteredToken = null;
    lastToken = null;
    if (serverUnlinked || !_registrar.registersWithBackend) {
      return;
    }
    try {
      await _tokenSource.deleteToken();
    } catch (error, stackTrace) {
      _log('FCM token delete failed', error, stackTrace);
    }
  }

  Future<void> _onTokenRefreshed(String token) async {
    if (!_sessionActive) {
      return;
    }
    try {
      await _register(token);
    } catch (error, stackTrace) {
      // Next bootstrap or login re-syncs the current token.
      _log('FCM refreshed token registration failed', error, stackTrace);
    }
  }

  Future<void> _register(String? token) async {
    lastToken = token;
    if (token == null || token.isEmpty) {
      return;
    }
    await _registrar.register(token);
    if (_registrar.registersWithBackend && _sessionActive) {
      backendRegisteredToken = token;
    }
  }

  /// Handle an inbound push; returns whether it was not a duplicate.
  bool handleIncoming(PushMessage message) {
    final accepted = _router.accept(message);
    return accepted;
  }

  void openFromPush(PushMessage message) {
    if (_router.accept(message)) {
      _router.openRelated(message);
    }
  }

  Future<void> dispose() async {
    await _refreshSubscription?.cancel();
    _refreshSubscription = null;
  }

  static void _log(String message, Object error, StackTrace? stackTrace) {
    developer.log(message, name: 'wrms.push', error: error, stackTrace: stackTrace);
  }
}
