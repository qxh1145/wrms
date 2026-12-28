import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for ResidentConsentApi
void main() {
  final instance = CfrmsApi().getResidentConsentApi();

  group(ResidentConsentApi, () {
    // Accept the active consent version
    //
    // Idempotently records the authenticated resident's acceptance of the active consent version; rejects outdated versions with 409 CONSENT_VERSION_OUTDATED.
    //
    //Future<ResidentConsentResponse> acceptResidentConsent(ResidentConsentRequest residentConsentRequest) async
    test('test acceptResidentConsent', () async {
      // TODO
    });

    // Get active consent content and acceptance state
    //
    // Returns the current consent version, content, and whether the authenticated resident has accepted that version.
    //
    //Future<ResidentConsentResponse> getResidentConsent() async
    test('test getResidentConsent', () async {
      // TODO
    });

  });
}
