import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for OfficerAccountEventsApi
void main() {
  final instance = CfrmsApi().getOfficerAccountEventsApi();

  group(OfficerAccountEventsApi, () {
    // List account history events (officer/leader)
    //
    // Returns a paginated list of ACCOUNT-scoped history events, newest first, for WARD_OFFICER and WARD_LEADER.
    //
    //Future<PageResultOfficerAccountEventResponse> listOfficerAccountEvents({ int page, int pageSize }) async
    test('test listOfficerAccountEvents', () async {
      // TODO
    });

  });
}
