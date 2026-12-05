import 'dart:convert';

import 'package:dio/dio.dart';

import '../enum_unknown.dart';

/// Shell-side parse of `ApiError` that never throws on unknown enum codes.
class ApiErrorBody {
  const ApiErrorBody({
    required this.code,
    required this.message,
    this.fields,
    this.rawCode,
  });

  /// Coerced code; unknown backend values become [kUnknownEnumValue].
  final String code;

  final String message;
  final List<Map<String, dynamic>>? fields;

  /// Original wire value before coercion (useful in logs/tests).
  final String? rawCode;

  bool get isAppVersionTooOld => rawCode == 'APP_VERSION_TOO_OLD';

  bool get isUnknownCode => code == kUnknownEnumValue;

  factory ApiErrorBody.fromJson(Map<String, dynamic> json) {
    final raw = json['code']?.toString();
    final fieldsRaw = json['fields'];
    List<Map<String, dynamic>>? fields;
    if (fieldsRaw is List) {
      fields = fieldsRaw
          .whereType<Map>()
          .map((e) => Map<String, dynamic>.from(e))
          .toList();
    }
    return ApiErrorBody(
      code: coerceApiErrorCode(raw),
      message: json['message']?.toString() ?? '',
      fields: fields,
      rawCode: raw,
    );
  }

  /// Parses response JSON without using generated [ApiError] / enum decode.
  /// Returns null when the payload is not an ApiError shape (no `code` field).
  static ApiErrorBody? tryParse(dynamic data) {
    try {
      Map<String, dynamic>? map;
      if (data is Map<String, dynamic>) {
        map = data;
      } else if (data is Map) {
        map = Map<String, dynamic>.from(data);
      } else if (data is String && data.isNotEmpty) {
        final decoded = jsonDecode(data);
        if (decoded is Map) {
          map = Map<String, dynamic>.from(decoded);
        }
      }
      if (map == null || !map.containsKey('code')) {
        return null;
      }
      return ApiErrorBody.fromJson(map);
    } catch (_) {
      return null;
    }
  }
}

/// Error body attached by [ShellInterceptor] on the real Dio call path.
ApiErrorBody? shellApiErrorOf(DioException err) {
  if (err.error is ApiErrorBody) {
    return err.error as ApiErrorBody;
  }
  return ApiErrorBody.tryParse(err.response?.data);
}
