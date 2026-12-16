import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminUnitsApi
void main() {
  final instance = CfrmsApi().getAdminUnitsApi();

  group(AdminUnitsApi, () {
    // Create processing unit
    //
    //Future createAdminUnit(AdminCreateUnitRequest adminCreateUnitRequest) async
    test('test createAdminUnit', () async {
      // TODO
    });

    // Get processing unit and assigned staff
    //
    //Future<AdminUnitDetailsResponse> getAdminUnit(String id) async
    test('test getAdminUnit', () async {
      // TODO
    });

    // Hide processing unit
    //
    //Future hideAdminUnit(String id) async
    test('test hideAdminUnit', () async {
      // TODO
    });

    // List assignable processing units
    //
    // Returns visible IN_SYSTEM units for TASK_ASSIGNEE account creation and editing.
    //
    //Future<AdminUnitsResponse> listAdminUnitAssignmentOptions() async
    test('test listAdminUnitAssignmentOptions', () async {
      // TODO
    });

    // List processing units
    //
    // Returns all processing units, including hidden units, with account counts.
    //
    //Future<AdminUnitsManagementResponse> listAdminUnits() async
    test('test listAdminUnits', () async {
      // TODO
    });

    // Unhide processing unit
    //
    //Future unhideAdminUnit(String id) async
    test('test unhideAdminUnit', () async {
      // TODO
    });

    // Update processing unit
    //
    //Future updateAdminUnit(String id, AdminUpdateUnitRequest adminUpdateUnitRequest) async
    test('test updateAdminUnit', () async {
      // TODO
    });

  });
}
