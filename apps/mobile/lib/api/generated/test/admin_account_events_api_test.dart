import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminAccountEventsApi
void main() {
  final instance = CfrmsApi().getAdminAccountEventsApi();

  group(AdminAccountEventsApi, () {
    // List account history events (admin)
    //
    // Returns a paginated list of ACCOUNT-scoped history events, newest first.
    //
    //Future<PageResultAdminAccountEventResponse> listAdminAccountEvents({ int page, int pageSize }) async
    test('test listAdminAccountEvents', () async {
      // TODO
    });

  });
}
