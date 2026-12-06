//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Technical API error code
enum ApiErrorCode {
  @JsonValue(r'VALIDATION_FAILED')
  VALIDATION_FAILED(r'VALIDATION_FAILED'),
  @JsonValue(r'MALFORMED_REQUEST')
  MALFORMED_REQUEST(r'MALFORMED_REQUEST'),
  @JsonValue(r'CLIENT_ERROR')
  CLIENT_ERROR(r'CLIENT_ERROR'),
  @JsonValue(r'UNAUTHENTICATED')
  UNAUTHENTICATED(r'UNAUTHENTICATED'),
  @JsonValue(r'FORBIDDEN')
  FORBIDDEN(r'FORBIDDEN'),
  @JsonValue(r'WRONG_PLATFORM')
  WRONG_PLATFORM(r'WRONG_PLATFORM'),
  @JsonValue(r'NOT_FOUND')
  NOT_FOUND(r'NOT_FOUND'),
  @JsonValue(r'METHOD_NOT_ALLOWED')
  METHOD_NOT_ALLOWED(r'METHOD_NOT_ALLOWED'),
  @JsonValue(r'NOT_ACCEPTABLE')
  NOT_ACCEPTABLE(r'NOT_ACCEPTABLE'),
  @JsonValue(r'CONFLICT')
  CONFLICT(r'CONFLICT'),
  @JsonValue(r'INVALID_STATE')
  INVALID_STATE(r'INVALID_STATE'),
  @JsonValue(r'GROUP_MERGED')
  GROUP_MERGED(r'GROUP_MERGED'),
  @JsonValue(r'IDEMPOTENCY_KEY_REUSED')
  IDEMPOTENCY_KEY_REUSED(r'IDEMPOTENCY_KEY_REUSED'),
  @JsonValue(r'UPLOAD_EXPIRED')
  UPLOAD_EXPIRED(r'UPLOAD_EXPIRED'),
  @JsonValue(r'PAYLOAD_TOO_LARGE')
  PAYLOAD_TOO_LARGE(r'PAYLOAD_TOO_LARGE'),
  @JsonValue(r'UNSUPPORTED_MEDIA_TYPE')
  UNSUPPORTED_MEDIA_TYPE(r'UNSUPPORTED_MEDIA_TYPE'),
  @JsonValue(r'APP_VERSION_TOO_OLD')
  APP_VERSION_TOO_OLD(r'APP_VERSION_TOO_OLD'),
  @JsonValue(r'TOO_MANY_REQUESTS')
  TOO_MANY_REQUESTS(r'TOO_MANY_REQUESTS'),
  @JsonValue(r'INTERNAL_ERROR')
  INTERNAL_ERROR(r'INTERNAL_ERROR'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const ApiErrorCode(this.value);

  final String value;

  @override
  String toString() => value;
}
