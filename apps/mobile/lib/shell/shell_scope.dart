import 'package:dio/dio.dart';
import 'package:flutter/widgets.dart';

import 'capture/capture_service.dart';
import 'config/app_config.dart';
import 'http/force_update_controller.dart';
import 'http/shell_api.dart';
import 'push/device_token_registrar.dart';
import 'push/firebase_push_token_source.dart';
import 'push/notification_router.dart';
import 'push/push_service.dart';
import 'queue/command_queue.dart';
import 'session/dev_session_client.dart';
import 'session/session_store.dart';

/// Root dependencies for the mobile shell (Story 0.14).
class ShellScope {
  ShellScope({
    required this.baseUrl,
    required this.sessionStore,
    required this.forceUpdate,
    required this.api,
    required this.commandQueue,
    required this.pushService,
    required this.deviceTokenRegistrar,
    required this.notificationRouter,
    required this.captureService,
    required this.configSource,
    required this.devSessionClient,
    required this.dio,
  });

  final String baseUrl;
  final SessionStore sessionStore;
  final ForceUpdateController forceUpdate;
  final ShellApi api;
  final Dio dio;
  final CommandQueue commandQueue;
  final PushService pushService;
  final DeviceTokenRegistrar deviceTokenRegistrar;
  final NotificationRouter notificationRouter;
  final CaptureService captureService;
  final AppConfigSource configSource;
  final DevSessionClient devSessionClient;

  static ShellScope create({
    required String baseUrl,
    required SessionStore sessionStore,
    ForceUpdateController? forceUpdate,
    PushTokenSource? pushTokenSource,
    DeviceTokenRegistrar? deviceTokenRegistrar,
    AppConfigSource? configSource,
    OpenRelatedObject? onOpenRelated,
    void Function()? onUnauthenticated,
    Dio? dio,
    bool useRealFcm = false,
  }) {
    final force = forceUpdate ?? ForceUpdateController();
    final router = NotificationRouter(onOpenRelated: onOpenRelated);
    final sharedDio = dio ??
        Dio(
          BaseOptions(
            baseUrl: baseUrl,
            connectTimeout: const Duration(seconds: 15),
            receiveTimeout: const Duration(seconds: 30),
          ),
        );
    final api = ShellApi(
      baseUrl: baseUrl,
      sessionStore: sessionStore,
      forceUpdate: force,
      onUnauthenticated: onUnauthenticated,
      dio: sharedDio,
    );
    // Real FCM and the HTTP registrar are switched together: FakePushTokenSource
    // tokens must never reach the API.
    final registrar = deviceTokenRegistrar ??
        (useRealFcm ? HttpDeviceTokenRegistrar(api.dio) : FakeDeviceTokenRegistrar());
    final tokenSource = pushTokenSource ??
        (useRealFcm ? FirebasePushTokenSource() : FakePushTokenSource());
    return ShellScope(
      baseUrl: baseUrl,
      sessionStore: sessionStore,
      forceUpdate: force,
      api: api,
      dio: api.dio,
      commandQueue: CommandQueue(dio: api.dio, sessionStore: sessionStore),
      pushService: PushService(
        tokenSource: tokenSource,
        registrar: registrar,
        router: router,
      ),
      deviceTokenRegistrar: registrar,
      notificationRouter: router,
      captureService: CaptureService(),
      configSource: configSource ??
          HttpAppConfigSource(() async {
            final response = await api.dio.get<Map<String, dynamic>>(
              '/api/v1/config',
              options: Options(
                extra: const {'skipUnauthenticated': true},
              ),
            );
            return response.data ?? const <String, dynamic>{};
          }),
      devSessionClient: DevSessionClient(dio: api.dio, sessionStore: sessionStore),
    );
  }
}

class ShellScopeProvider extends InheritedWidget {
  const ShellScopeProvider({
    super.key,
    required this.scope,
    required super.child,
  });

  final ShellScope scope;

  static ShellScope of(BuildContext context) {
    final provider =
        context.dependOnInheritedWidgetOfExactType<ShellScopeProvider>();
    assert(provider != null, 'ShellScopeProvider not found');
    return provider!.scope;
  }

  @override
  bool updateShouldNotify(ShellScopeProvider oldWidget) =>
      scope != oldWidget.scope;
}
