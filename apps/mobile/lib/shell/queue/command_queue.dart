import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:dio/dio.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';
import 'package:uuid/uuid.dart';

import '../http/shell_headers.dart';
import '../session/session_store.dart';
import 'queued_command.dart';

/// On-device retry queue for Idempotency-Key commands (AD-19 / A5).
///
/// Story 0.14 ships the framework; Story 8.1/8.2 feed Minh chứng submissions.
class CommandQueue {
  CommandQueue({
    required Dio dio,
    required SessionStore sessionStore,
    Directory? storageDir,
    Future<Directory> Function()? documentsDirectory,
  })  : _dio = dio,
        _sessionStore = sessionStore,
        _storageDir = storageDir,
        _documentsDirectory =
            documentsDirectory ?? getApplicationDocumentsDirectory;

  final Dio _dio;
  final SessionStore _sessionStore;
  Directory? _storageDir;
  final Future<Directory> Function() _documentsDirectory;
  final _uuid = const Uuid();
  Future<void> _mutex = Future<void>.value();

  static const _fileName = 'idempotent_command_queue.json';

  Future<T> _withLock<T>(Future<T> Function() action) {
    final previous = _mutex;
    final completer = Completer<void>();
    _mutex = completer.future;
    return previous
        .catchError((_) {})
        .then((_) => action())
        .whenComplete(completer.complete);
  }

  Future<Directory> _dir() async {
    if (_storageDir != null) {
      return _storageDir!;
    }
    final base = await _documentsDirectory();
    final dir = Directory(p.join(base.path, 'shell_queue'));
    if (!await dir.exists()) {
      await dir.create(recursive: true);
    }
    _storageDir = dir;
    return dir;
  }

  Future<File> _file() async {
    final dir = await _dir();
    return File(p.join(dir.path, _fileName));
  }

  Future<List<QueuedCommand>> _readItems() async {
    final file = await _file();
    if (!await file.exists()) {
      return [];
    }
    final raw = await file.readAsString();
    if (raw.trim().isEmpty) {
      return [];
    }
    final decoded = jsonDecode(raw) as List<dynamic>;
    return decoded
        .map((e) => QueuedCommand.fromJson(Map<String, dynamic>.from(e as Map)))
        .toList();
  }

  Future<void> _writeItems(List<QueuedCommand> items) async {
    final file = await _file();
    await file.writeAsString(
      jsonEncode(items.map((e) => e.toJson()).toList()),
      flush: true,
    );
  }

  void _assertJsonEncodable(Object? body) {
    if (body == null) {
      return;
    }
    try {
      jsonEncode(body);
    } on JsonUnsupportedObjectError catch (err) {
      throw ArgumentError.value(
        body,
        'body',
        'QueuedCommand body must be JSON-encodable '
            '(got ${err.unsupportedObject?.runtimeType ?? body.runtimeType}).',
      );
    }
  }

  Future<List<QueuedCommand>> list() => _withLock(_readItems);

  /// Enqueues a command that failed due to network loss, keeping [idempotencyKey].
  ///
  /// [body] must be JSON-encodable (e.g. `FormData` is not supported here).
  Future<QueuedCommand> enqueue({
    required String method,
    required String path,
    required String idempotencyKey,
    Object? body,
    Map<String, String> headers = const {},
  }) async {
    _assertJsonEncodable(body);
    return _withLock(() async {
      final items = await _readItems();
      final command = QueuedCommand(
        id: _uuid.v4(),
        method: method,
        path: path,
        idempotencyKey: idempotencyKey,
        body: body,
        headers: headers,
      );
      items.add(command);
      await _writeItems(items);
      return command;
    });
  }

  /// Removes a queued command by [commandId]; returns whether it was present.
  Future<bool> remove(String commandId) {
    return _withLock(() async {
      final items = await _readItems();
      final before = items.length;
      items.removeWhere((e) => e.id == commandId);
      if (items.length == before) {
        return false;
      }
      await _writeItems(items);
      return true;
    });
  }

  /// Replays a queued command with the **same** Idempotency-Key.
  Future<Response<dynamic>> retry(String commandId) async {
    final command = await _withLock(() async {
      final items = await _readItems();
      final index = items.indexWhere((e) => e.id == commandId);
      if (index < 0) {
        throw StateError('Queued command not found: $commandId');
      }
      return items[index];
    });
    final token = await _sessionStore.readToken();
    final headers = {
      ...shellHeaders(bearerToken: token),
      ...command.headers,
      'Idempotency-Key': command.idempotencyKey,
    };

    try {
      final response = await _dio.request<dynamic>(
        command.path,
        data: command.body,
        options: Options(method: command.method, headers: headers),
      );
      await remove(command.id);
      return response;
    } on DioException catch (e) {
      if (!_isNetworkFailure(e) && _isPermanentClientFailure(e)) {
        // Drop non-retryable business/validation rejections (e.g. 409 INVALID_STATE)
        // so they do not stay stuck in the queue indefinitely.
        await remove(command.id);
      }
      rethrow;
    }
  }

  /// Convenience: run [send]; on network failure keep the command with [idempotencyKey].
  ///
  /// [body] must be JSON-encodable so it can be persisted if the network fails.
  Future<Response<dynamic>> sendOrEnqueue({
    required String method,
    required String path,
    required String idempotencyKey,
    Object? body,
    Map<String, String> headers = const {},
  }) async {
    _assertJsonEncodable(body);
    final token = await _sessionStore.readToken();
    final merged = {
      ...shellHeaders(bearerToken: token),
      ...headers,
      'Idempotency-Key': idempotencyKey,
    };
    try {
      return await _dio.request<dynamic>(
        path,
        data: body,
        options: Options(method: method, headers: merged),
      );
    } on DioException catch (e) {
      if (_isNetworkFailure(e)) {
        await enqueue(
          method: method,
          path: path,
          idempotencyKey: idempotencyKey,
          body: body,
          headers: headers,
        );
      }
      rethrow;
    }
  }

  bool _isNetworkFailure(DioException e) {
    return e.type == DioExceptionType.connectionError ||
        e.type == DioExceptionType.connectionTimeout ||
        e.type == DioExceptionType.receiveTimeout ||
        e.type == DioExceptionType.sendTimeout ||
        e.error is SocketException;
  }

  bool _isPermanentClientFailure(DioException e) {
    final status = e.response?.statusCode;
    if (status == null) {
      return false;
    }
    return status >= 400 &&
        status < 500 &&
        status != 401 &&
        status != 408 &&
        status != 426 &&
        status != 429;
  }
}
