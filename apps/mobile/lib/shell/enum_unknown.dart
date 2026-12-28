import 'package:cfrms_api/cfrms_api.dart';

/// Maps an unexpected backend enum value to [kUnknownEnumValue] (AD-1 rule 6).
///
/// Generated dart-dio enums use `unknownDefaultOpenApi` (via
/// `enumUnknownDefaultCase=true`) on the real JSON decode path. The shell
/// surfaces that case to the app as [kUnknownEnumValue] (`UNKNOWN`).
const String kUnknownEnumValue = 'UNKNOWN';

/// Wire value emitted by OpenAPI Generator for the unknown-enum fallback case.
const String kGeneratedUnknownEnumWire = 'unknown_default_open_api';

/// Known [HealthStatus] wire values from the OpenAPI contract (not the fallback).
const Set<String> kKnownHealthStatuses = {
  'UP',
  'DOWN',
};

/// Known [ApiErrorCode] wire values from the OpenAPI contract (not the fallback).
const Set<String> kKnownApiErrorCodes = {
  'VALIDATION_FAILED',
  'MALFORMED_REQUEST',
  'CLIENT_ERROR',
  'UNAUTHENTICATED',
  'FORBIDDEN',
  'WRONG_PLATFORM',
  'ACCOUNT_LOCKED',
  'PASSWORD_CHANGE_REQUIRED',
  'NOT_FOUND',
  'METHOD_NOT_ALLOWED',
  'NOT_ACCEPTABLE',
  'CONFLICT',
  'ALREADY_EXISTS',
  'UNIT_HAS_ASSIGNEES',
  'PILOT_DOMAIN_PROTECTED',
  'INVALID_STATE',
  'CANNOT_LOCK_SELF',
  'GROUP_MERGED',
  'IDEMPOTENCY_KEY_REUSED',
  'CONSENT_VERSION_OUTDATED',
  'UPLOAD_EXPIRED',
  'PAYLOAD_TOO_LARGE',
  'UNSUPPORTED_MEDIA_TYPE',
  'APP_VERSION_TOO_OLD',
  'LOGIN_LOCKED',
  'TOO_MANY_REQUESTS',
  'ZALO_UNAVAILABLE',
  'INTERNAL_ERROR',
};

/// Returns [raw] when it is a known API error code; otherwise [kUnknownEnumValue].
String coerceApiErrorCode(String? raw) {
  if (raw == null || raw.isEmpty) {
    return kUnknownEnumValue;
  }
  if (kKnownApiErrorCodes.contains(raw)) {
    return raw;
  }
  return kUnknownEnumValue;
}

/// Returns [raw] when present in [known]; otherwise [kUnknownEnumValue].
String coerceEnumValue(String? raw, Set<String> known) {
  if (raw == null || raw.isEmpty) {
    return kUnknownEnumValue;
  }
  if (known.contains(raw)) {
    return raw;
  }
  return kUnknownEnumValue;
}

/// App-facing label for a generated [HealthStatus] after real response decode.
String healthStatusForApp(HealthStatus status) {
  if (status == HealthStatus.unknownDefaultOpenApi) {
    return kUnknownEnumValue;
  }
  return status.value;
}

/// App-facing label for a generated [ApiErrorCode] after real response decode.
String apiErrorCodeForApp(ApiErrorCode code) {
  if (code == ApiErrorCode.unknownDefaultOpenApi) {
    return kUnknownEnumValue;
  }
  return code.value;
}

/// OpenAPI-documented enum wire values from the generated client (excludes fallback).
Set<String> documentedApiErrorCodeValues() => ApiErrorCode.values
    .where((e) => e != ApiErrorCode.unknownDefaultOpenApi)
    .map((e) => e.value)
    .toSet();

Set<String> documentedHealthStatusValues() => HealthStatus.values
    .where((e) => e != HealthStatus.unknownDefaultOpenApi)
    .map((e) => e.value)
    .toSet();
