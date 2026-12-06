import 'package:dio/dio.dart';

import '../session/session_store.dart';
import 'api_error_body.dart';
import 'force_update_controller.dart';
import 'shell_headers.dart';

/// Attaches shell headers, Bearer token, and handles 426 force-update.
///
/// On HTTP error responses with an `ApiError` JSON body, attaches a shell
/// [ApiErrorBody] (unknown codes → [kUnknownEnumValue]) as [DioException.error]
/// so callers never go through generated enum decode for those bodies.
class ShellInterceptor extends Interceptor {
  ShellInterceptor({
    required SessionStore sessionStore,
    required ForceUpdateController forceUpdate,
    this.onUnauthenticated,
  })  : _sessionStore = sessionStore,
        _forceUpdate = forceUpdate;

  final SessionStore _sessionStore;
  final ForceUpdateController _forceUpdate;
  final void Function()? onUnauthenticated;

  @override
  Future<void> onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) async {
    final token = await _sessionStore.readToken();
    final headers = shellHeaders(bearerToken: token);
    headers.forEach((key, value) {
      options.headers.putIfAbsent(key, () => value);
    });
    handler.next(options);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    final response = err.response;
    final body = ApiErrorBody.tryParse(response?.data);

    if (response != null && response.statusCode == 426) {
      if (body == null || body.isAppVersionTooOld || body.rawCode == null) {
        _forceUpdate.block(
          message: body?.message ??
              'Phiên bản ứng dụng đã cũ. Vui lòng cập nhật.',
        );
      }
    }
    if (response != null && response.statusCode == 401) {
      // Soft loads (e.g. About → GET /config) must not wipe a stored session.
      final skip = err.requestOptions.extra['skipUnauthenticated'] == true;
      if (!skip) {
        onUnauthenticated?.call();
      }
    }

    if (body != null) {
      handler.next(err.copyWith(error: body));
      return;
    }
    handler.next(err);
  }
}
