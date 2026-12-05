import 'package:dio/dio.dart';

import '../http/shell_headers.dart';
import 'session_store.dart';

/// Calls local-only `POST /api/v1/auth/dev-session` (Story 0.7 — present in API).
class DevSessionClient {
  DevSessionClient({
    required Dio dio,
    required SessionStore sessionStore,
  })  : _dio = dio,
        _sessionStore = sessionStore;

  final Dio _dio;
  final SessionStore _sessionStore;

  /// Issues a TASK_ASSIGNEE Bearer session and stores the token.
  Future<String> issueTaskAssigneeSession() async {
    final response = await _dio.post<Map<String, dynamic>>(
      '/api/v1/auth/dev-session',
      data: {'role': 'TASK_ASSIGNEE'},
      options: Options(headers: shellHeaders()),
    );
    final token = response.data?['token']?.toString();
    if (token == null || token.isEmpty) {
      throw StateError('dev-session did not return a Bearer token');
    }
    await _sessionStore.writeToken(token);
    return token;
  }
}
