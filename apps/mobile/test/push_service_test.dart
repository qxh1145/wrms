import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';
import 'package:wrms/shell/push/notification_router.dart';
import 'package:wrms/shell/push/push_message.dart';
import 'package:wrms/shell/push/push_service.dart';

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
