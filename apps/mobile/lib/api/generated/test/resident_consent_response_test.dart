import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';

// tests for ResidentConsentResponse
void main() {
  final ResidentConsentResponse? instance = /* ResidentConsentResponse(...) */ null;
  // TODO add properties to the entity

  group(ResidentConsentResponse, () {
    // Whether the authenticated resident has accepted the active version
    // bool consented
    test('to test the property `consented`', () async {
      // TODO
    });

    // UTC timestamp when the resident accepted the active version, or null if not yet accepted
    // DateTime consentedAt
    test('to test the property `consentedAt`', () async {
      // TODO
    });

    // Active consent content configured in system settings
    // String content
    test('to test the property `content`', () async {
      // TODO
    });

    // Active consent text version
    // int version
    test('to test the property `version`', () async {
      // TODO
    });

  });
}
