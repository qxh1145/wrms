import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminSettingsApi
void main() {
  final instance = CfrmsApi().getAdminSettingsApi();

  group(AdminSettingsApi, () {
    // List system settings
    //
    // Returns all non-secret system settings with their value types and last update timestamps.
    //
    //Future<AdminSettingsResponse> listAdminSettings() async
    test('test listAdminSettings', () async {
      // TODO
    });

    // Update system setting
    //
    // Updates a single non-secret setting, records a CONFIG history event, and increments consent_version when consent_text changes.
    //
    //Future<AdminSettingItemResponse> updateAdminSetting(String key, AdminUpdateSettingRequest adminUpdateSettingRequest) async
    test('test updateAdminSetting', () async {
      // TODO
    });

  });
}
