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

  static const _fileName = 'idempotent_command_queue.json';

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

  Future<List<QueuedCommand>> list() async {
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

  Future<void> _save(List<QueuedCommand> items) async {
    final file = await _file();
    await file.writeAsString(
      jsonEncode(items.map((e) => e.toJson()).toList()),
    );
  }

  /// Enqueues a command that failed due to network loss, keeping [idempotencyKey].
  Future<QueuedCommand> enqueue({
    required String method,
    required String path,
    required String idempotencyKey,
    Object? body,
    Map<String, String> headers = const {},
  }) async {
    final items = await list();
    final command = QueuedCommand(
      id: _uuid.v4(),
      method: method,
      path: path,
      idempotencyKey: idempotencyKey,
      body: body,
      headers: headers,
    );
    items.add(command);
    await _save(items);
    return command;
  }

  /// Replays a queued command with the **same** Idempotency-Key.
  Future<Response<dynamic>> retry(String commandId) async {
    final items = await list();
    final index = items.indexWhere((e) => e.id == commandId);
    if (index < 0) {
      throw StateError('Queued command not found: $commandId');
    }
    final command = items[index];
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
      items.removeAt(index);
      await _save(items);
      return response;
    } on DioException catch (e) {
      if (_isNetworkFailure(e)) {
        rethrow;
      }
      // Non-network failures leave the item for the feature layer to decide
      // (e.g. INVALID_STATE on cancelled task — Story 8.2).
      rethrow;
    }
  }

  /// Convenience: run [send]; on network failure keep the command with [idempotencyKey].
  Future<Response<dynamic>> sendOrEnqueue({
    required String method,
    required String path,
    required String idempotencyKey,
    Object? body,
    Map<String, String> headers = const {},
  }) async {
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
}
