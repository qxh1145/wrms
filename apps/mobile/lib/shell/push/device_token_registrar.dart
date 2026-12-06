/// Hook for registering an FCM device token with the backend (AD-10).
///
/// Real `POST` route lands in Story 1.6. Story 0.14 verifies the shell calls
/// this seam with a [FakeDeviceTokenRegistrar].
abstract class DeviceTokenRegistrar {
  Future<void> register(String fcmToken);
}

/// Records calls for tests / local shell without Story 1.6.
class FakeDeviceTokenRegistrar implements DeviceTokenRegistrar {
  final List<String> registeredTokens = [];

  @override
  Future<void> register(String fcmToken) async {
    registeredTokens.add(fcmToken);
  }
}
