import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_message.dart';
import 'package:wrms/shell/push/push_service.dart';

class _RecordingAdapter implements HttpClientAdapter {
  String? method;
  String? path;
  Object? data;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    method = options.method;
    path = options.path;
    data = options.data;
    return ResponseBody.fromString('', 204);
  }
}

void main() {
  test('syncTokenAfterSession registers via fake seam', () async {
    final registrar = FakeDeviceTokenRegistrar();
    final service = PushService(
      tokenSource: FakePushTokenSource('fcm-abc'),
      registrar: registrar,
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();

    expect(registrar.registeredTokens, ['fcm-abc']);
    expect(service.lastToken, 'fcm-abc');
    expect(service.backendRegisteredToken, isNull);
  });

  test('backendRegisteredToken is set only for backend registrars', () async {
    final service = PushService(
      tokenSource: FakePushTokenSource('fcm-real'),
      registrar: FakeDeviceTokenRegistrar(registersWithBackend: true),
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();

    expect(service.backendRegisteredToken, 'fcm-real');
  });

  test('refreshed token is registered while the session is active', () async {
    final source = FakePushTokenSource('fcm-1');
    final registrar = FakeDeviceTokenRegistrar(registersWithBackend: true);
    final service = PushService(
      tokenSource: source,
      registrar: registrar,
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();
    source.emitRefresh('fcm-2');
    await Future<void>.delayed(Duration.zero);

    expect(registrar.registeredTokens, ['fcm-1', 'fcm-2']);
    expect(service.backendRegisteredToken, 'fcm-2');
  });

  test('refreshed token is ignored after the session ends', () async {
    final source = FakePushTokenSource('fcm-1');
    final registrar = FakeDeviceTokenRegistrar(registersWithBackend: true);
    final service = PushService(
      tokenSource: source,
      registrar: registrar,
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();
    await service.endSession(serverUnlinked: true);
    source.emitRefresh('fcm-2');
    await Future<void>.delayed(Duration.zero);

    expect(registrar.registeredTokens, ['fcm-1']);
    expect(service.backendRegisteredToken, isNull);
    expect(source.deleteCount, 0);
  });

  test('endSession deletes FCM token when the server did not unlink it', () async {
    final source = FakePushTokenSource('fcm-1');
    final service = PushService(
      tokenSource: source,
      registrar: FakeDeviceTokenRegistrar(registersWithBackend: true),
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();
    await service.endSession(serverUnlinked: false);

    expect(source.deleteCount, 1);
    expect(service.backendRegisteredToken, isNull);
  });

  test('endSession never deletes the token for the fake registrar', () async {
    final source = FakePushTokenSource('fcm-1');
    final service = PushService(
      tokenSource: source,
      registrar: FakeDeviceTokenRegistrar(),
      router: NotificationRouter(),
    );

    await service.syncTokenAfterSession();
    await service.endSession(serverUnlinked: false);

    expect(source.deleteCount, 0);
  });

  test('HttpDeviceTokenRegistrar posts the token to the device-token API', () async {
    final adapter = _RecordingAdapter();
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'))
      ..httpClientAdapter = adapter;

    await HttpDeviceTokenRegistrar(dio).register('fcm-real');

    expect(adapter.method, 'POST');
    expect(adapter.path, '/api/v1/assignee/device-token');
    expect(adapter.data, {'token': 'fcm-real'});
  });

  test('duplicate notification id is dropped', () {
    final opened = <PushMessage>[];
    final router = NotificationRouter(onOpenRelated: opened.add);
    final service = PushService(
      tokenSource: FakePushTokenSource(),
      registrar: FakeDeviceTokenRegistrar(),
      router: router,
    );

    final first = PushMessage(notificationId: 'n1', objectId: 'task-1');
    final dup = PushMessage(notificationId: 'n1', objectId: 'task-1');

    expect(service.handleIncoming(first), isTrue);
    expect(service.handleIncoming(dup), isFalse);

    router.openRelated(first);
    expect(opened.single.objectId, 'task-1');
  });

  test('openFromPush deduplicates repeated notificationId', () {
    final opened = <PushMessage>[];
    final router = NotificationRouter(onOpenRelated: opened.add);
    final service = PushService(
      tokenSource: FakePushTokenSource(),
      registrar: FakeDeviceTokenRegistrar(),
      router: router,
    );

    final first = PushMessage(notificationId: 'open-1', objectId: 'task-1');
    final dup = PushMessage(notificationId: 'open-1', objectId: 'task-1');

    service.openFromPush(first);
    service.openFromPush(dup);

    expect(opened, hasLength(1));
    expect(opened.single.objectId, 'task-1');
  });
}
