import 'package:dio/dio.dart';

/// Hook for registering an FCM device token with the backend (AD-10 / Story 1.6).
abstract class DeviceTokenRegistrar {
  Future<void> register(String fcmToken);
}

/// Records calls for tests / local shell without a live API.
class FakeDeviceTokenRegistrar implements DeviceTokenRegistrar {
  final List<String> registeredTokens = [];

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
  Future<void> register(String fcmToken) async {
    await _dio.post<void>(
      '/api/v1/assignee/device-token',
      data: <String, dynamic>{'token': fcmToken},
    );
  }
}
