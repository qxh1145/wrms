import 'push_message.dart';

typedef OpenRelatedObject = void Function(PushMessage message);

/// Deduplicates pushes by notification id and forwards open intents (AD-10).
class NotificationRouter {
  NotificationRouter({OpenRelatedObject? onOpenRelated})
      : _onOpenRelated = onOpenRelated;

  final OpenRelatedObject? _onOpenRelated;
  final Set<String> _seenIds = {};

  /// Returns `true` when the message is new and should be shown / handled.
  bool accept(PushMessage message) {
    if (message.notificationId.isEmpty) {
      return true;
    }
    if (_seenIds.contains(message.notificationId)) {
      return false;
    }
    _seenIds.add(message.notificationId);
    return true;
  }

  void openRelated(PushMessage message) {
    _onOpenRelated?.call(message);
  }

  void clearSeenForTests() => _seenIds.clear();
}
