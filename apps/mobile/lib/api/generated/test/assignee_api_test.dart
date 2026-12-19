import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AssigneeApi
void main() {
  final instance = CfrmsApi().getAssigneeApi();

  group(AssigneeApi, () {
    // Register FCM device token
    //
    // Registers the device FCM token for the authenticated TASK_ASSIGNEE. If the token already exists for another account, it is reassigned to this account.
    //
    //Future registerDeviceToken(DeviceTokenRequest deviceTokenRequest) async
    test('test registerDeviceToken', () async {
      // TODO
    });

  });
}
