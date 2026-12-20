import 'package:dio/dio.dart';

/// Hook for registering an FCM device token with the backend (AD-10 / Story 1.6).
abstract class DeviceTokenRegistrar {
  Future<void> register(String fcmToken);

  /// Whether [register] stores the token on the backend, so logout may ask
  /// the server to unlink it.
  bool get registersWithBackend;
}

/// Records calls for tests / local shell without a live API.
///
/// Default registrar until Firebase is wired (M6): [FakePushTokenSource] only
/// yields a placeholder token, which must never reach the backend.
class FakeDeviceTokenRegistrar implements DeviceTokenRegistrar {
  FakeDeviceTokenRegistrar({this.registersWithBackend = false});

  final List<String> registeredTokens = [];

  @override
  final bool registersWithBackend;

  @override
  Future<void> register(String fcmToken) async {
    registeredTokens.add(fcmToken);
  }
}

/// Posts the FCM token to `POST /api/v1/assignee/device-token`.
class HttpDeviceTokenRegistrar implements DeviceTokenRegistrar {
  HttpDeviceTokenRegistrar(this._dio);

  final Dio _dio;

  @override
  bool get registersWithBackend => true;

  @override
  Future<void> register(String fcmToken) async {
    await _dio.post<void>(
      '/api/v1/assignee/device-token',
      data: <String, dynamic>{'token': fcmToken},
    );
  }
}
