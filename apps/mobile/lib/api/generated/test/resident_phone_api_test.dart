import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for ResidentPhoneApi
void main() {
  final instance = CfrmsApi().getResidentPhoneApi();

  group(ResidentPhoneApi, () {
    // Register resident phone
    //
    // Completes first-time resident registration with a Zalo phone token. Does not overwrite an existing registration.
    //
    //Future<ResidentPhoneResponse> registerResidentPhone(ResidentPhoneRequest residentPhoneRequest) async
    test('test registerResidentPhone', () async {
      // TODO
    });

  });
}
