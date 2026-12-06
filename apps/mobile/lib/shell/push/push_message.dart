/// Minimal push payload (AD-10 rule 5): id, type, object id, fixed title.
class PushMessage {
  const PushMessage({
    required this.notificationId,
    this.type,
    this.objectId,
    this.title,
    this.data = const {},
  });

  final String notificationId;
  final String? type;
  final String? objectId;
  final String? title;
  final Map<String, String> data;

  factory PushMessage.fromData(Map<String, dynamic> data) {
    String? pick(String key) {
      final value = data[key];
      return value?.toString();
    }

    final id = pick('notificationId') ??
        pick('id') ??
        pick('notification_id') ??
        '';
    return PushMessage(
      notificationId: id,
      type: pick('type'),
      objectId: pick('objectId') ?? pick('object_id'),
      title: pick('title'),
      data: data.map((k, v) => MapEntry(k, v?.toString() ?? '')),
    );
  }
}
