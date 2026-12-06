import 'package:cfrms_api/cfrms_api.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/enum_unknown.dart';
import 'package:wrms/shell/http/api_error_body.dart';

void main() {
  test('unknown api error code becomes UNKNOWN', () {
    expect(coerceApiErrorCode('BRAND_NEW_CODE'), kUnknownEnumValue);
    expect(coerceApiErrorCode('APP_VERSION_TOO_OLD'), 'APP_VERSION_TOO_OLD');
  });

  test('ApiErrorBody coerces unknown without throwing', () {
    final body = ApiErrorBody.fromJson({
      'code': 'SOMETHING_FUTURE',
      'message': 'lạ',
      'fields': null,
    });
    expect(body.code, kUnknownEnumValue);
    expect(body.rawCode, 'SOMETHING_FUTURE');
    expect(body.isUnknownCode, isTrue);
  });

  test(
    'generated ApiError.fromJson maps unknown code via unknownDefaultOpenApi; '
    'shell surfaces UNKNOWN',
    () {
      final known = ApiError.fromJson({
        'code': ApiErrorCode.APP_VERSION_TOO_OLD.value,
        'message': 'Phiên bản ứng dụng đã cũ. Vui lòng cập nhật.',
      });
      expect(known.code, ApiErrorCode.APP_VERSION_TOO_OLD);
      expect(apiErrorCodeForApp(known.code), 'APP_VERSION_TOO_OLD');

      // Real generated decode path (enumUnknownDefaultCase + unknownEnumValue).
      final unknown = ApiError.fromJson({
        'code': 'SOMETHING_FUTURE',
        'message': 'lạ',
      });
      expect(unknown.code, ApiErrorCode.unknownDefaultOpenApi);
      expect(apiErrorCodeForApp(unknown.code), kUnknownEnumValue);

      final viaShell = ApiErrorBody.fromJson({
        'code': 'SOMETHING_FUTURE',
        'message': 'lạ',
      });
      expect(viaShell.code, kUnknownEnumValue);
      expect(viaShell.isUnknownCode, isTrue);

      expect(kKnownApiErrorCodes, documentedApiErrorCodeValues());
      expect(kKnownHealthStatuses, documentedHealthStatusValues());
    },
  );
}
