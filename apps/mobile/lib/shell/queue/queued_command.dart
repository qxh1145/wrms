/// A write command that must keep a stable Idempotency-Key across retries (AD-19).
class QueuedCommand {
  QueuedCommand({
    required this.id,
    required this.method,
    required this.path,
    required this.idempotencyKey,
    this.body,
    this.headers = const {},
    DateTime? enqueuedAt,
  }) : enqueuedAt = enqueuedAt ?? DateTime.now().toUtc();

  final String id;
  final String method;
  final String path;
  final String idempotencyKey;
  final Object? body;
  final Map<String, String> headers;
  final DateTime enqueuedAt;

  Map<String, dynamic> toJson() => {
        'id': id,
        'method': method,
        'path': path,
        'idempotencyKey': idempotencyKey,
        'body': body,
        'headers': headers,
        'enqueuedAt': enqueuedAt.toIso8601String(),
      };

  factory QueuedCommand.fromJson(Map<String, dynamic> json) {
    return QueuedCommand(
      id: json['id'] as String,
      method: json['method'] as String,
      path: json['path'] as String,
      idempotencyKey: json['idempotencyKey'] as String,
      body: json['body'],
      headers: Map<String, String>.from(
        (json['headers'] as Map?)?.map(
              (k, v) => MapEntry(k.toString(), v.toString()),
            ) ??
            {},
      ),
      enqueuedAt: DateTime.parse(json['enqueuedAt'] as String),
    );
  }
}
