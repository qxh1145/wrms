import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminUnitsApi
void main() {
  final instance = CfrmsApi().getAdminUnitsApi();

  group(AdminUnitsApi, () {
    // List active in-system units
    //
    // Returns visible IN_SYSTEM processing units ordered by name for TASK_ASSIGNEE assignment.
    //
    //Future<AdminUnitsResponse> listAdminUnits() async
    test('test listAdminUnits', () async {
      // TODO
    });

  });
}
