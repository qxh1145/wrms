import 'device_token_registrar.dart';
import 'notification_router.dart';
import 'push_message.dart';

/// Abstraction over FCM so tests run without Firebase config (M6 pending).
abstract class PushTokenSource {
  Future<String?> getToken();
}

/// Stub used until `google-services.json` + Firebase project are wired (M6).
class FakePushTokenSource implements PushTokenSource {
  FakePushTokenSource([this.token = 'fake-fcm-token']);

  final String? token;

  @override
  Future<String?> getToken() async => token;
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

  /// Call once a session exists (Story 0.14 AC / Story 1.6 will own login timing).
  Future<void> syncTokenAfterSession() async {
    final token = await _tokenSource.getToken();
    lastToken = token;
    if (token != null && token.isNotEmpty) {
      await _registrar.register(token);
    }
  }

  /// Handle an inbound push; returns whether it was not a duplicate.
  bool handleIncoming(PushMessage message) {
    final accepted = _router.accept(message);
    return accepted;
  }

  void openFromPush(PushMessage message) {
    if (_router.accept(message) || message.notificationId.isNotEmpty) {
      _router.openRelated(message);
    }
  }
}
