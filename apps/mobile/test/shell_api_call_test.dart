import 'dart:convert';

import 'package:cfrms_api/cfrms_api.dart';
import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/enum_unknown.dart';
import 'package:wrms/shell/http/api_error_body.dart';
import 'package:wrms/shell/http/force_update_controller.dart';
import 'package:wrms/shell/http/shell_api.dart';
import 'package:wrms/shell/session/memory_session_store.dart';

/// Dio adapter that returns a fixed status + JSON body for every request.
class _FixedJsonAdapter implements HttpClientAdapter {
  _FixedJsonAdapter({required this.statusCode, required this.body});

  final int statusCode;
  final Map<String, dynamic> body;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    return ResponseBody.fromString(
      jsonEncode(body),
      statusCode,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  }
}

ShellApi _shellWithAdapter(HttpClientAdapter adapter) {
  final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
  dio.httpClientAdapter = adapter;
  return ShellApi(
    baseUrl: 'http://example.test',
    sessionStore: MemorySessionStore(),
    forceUpdate: ForceUpdateController(),
    dio: dio,
  );
}

void main() {
  test(
    'ShellApi HTTP error with unknown ApiErrorCode reaches app as UNKNOWN',
    () async {
      final shell = _shellWithAdapter(
        _FixedJsonAdapter(
          statusCode: 409,
          body: {
            'code': 'SOMETHING_FUTURE',
            'message': 'Mã lỗi chưa có trong client',
          },
        ),
      );

      late final DioException err;
      try {
        await shell.health.health();
        fail('expected DioException');
      } on DioException catch (e) {
        err = e;
      }

      final body = shellApiErrorOf(err);
      expect(body, isNotNull);
      expect(body!.code, kUnknownEnumValue);
      expect(body.rawCode, 'SOMETHING_FUTURE');
      expect(body.message, 'Mã lỗi chưa có trong client');
      expect(body.isUnknownCode, isTrue);
      // Error reaching the app is shell ApiErrorBody, not a generated enum decode failure.
      expect(err.error, same(body));
    },
  );

  test(
    'ShellApi health succeeds for known HealthStatus UP',
    () async {
      final shell = _shellWithAdapter(
        _FixedJsonAdapter(
          statusCode: 200,
          body: {
            'status': 'UP',
            'db': 'UP',
            'ai': 'UP',
            'jobs': <Object>[],
          },
        ),
      );

      final response = await shell.health.health();
      expect(response.statusCode, 200);
      expect(response.data!.status, HealthStatus.UP);
      expect(response.data!.db, HealthStatus.UP);
      expect(healthStatusForApp(response.data!.status), 'UP');
    },
  );

  test(
    'ShellApi health succeeds for unknown HealthStatus DEGRADED as UNKNOWN',
    () async {
      final shell = _shellWithAdapter(
        _FixedJsonAdapter(
          statusCode: 200,
          body: {
            'status': 'DEGRADED',
            'db': 'UP',
            'ai': 'UP',
            'jobs': <Object>[],
          },
        ),
      );

      // Real decode path: generated HealthResponse.fromJson + unknownEnumValue.
      final response = await shell.health.health();
      expect(response.statusCode, 200);
      expect(response.data, isNotNull);
      expect(response.data!.status, HealthStatus.unknownDefaultOpenApi);
      expect(response.data!.db, HealthStatus.UP);
      // App-facing value for AD-1 rule 6.
      expect(healthStatusForApp(response.data!.status), kUnknownEnumValue);
      expect(healthStatusForApp(response.data!.db), 'UP');
    },
  );
}
