import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminUsersApi
void main() {
  final instance = CfrmsApi().getAdminUsersApi();

  group(AdminUsersApi, () {
    // Create staff account
    //
    // Creates a WARD_OFFICER, WARD_LEADER, TASK_ASSIGNEE, or ADMIN account with an initial password requiring change on first login.
    //
    //Future<AdminUserResponse> createAdminUser(AdminCreateUserRequest adminCreateUserRequest) async
    test('test createAdminUser', () async {
      // TODO
    });

    // Get staff account details
    //
    // Returns details for a non-resident user by id, or 404 when not found or RESIDENT.
    //
    //Future<AdminUserResponse> getAdminUser(String id) async
    test('test getAdminUser', () async {
      // TODO
    });

    // List staff accounts
    //
    // Returns a paginated list of staff accounts excluding RESIDENT users, filterable by role, unitId, and locked status.
    //
    //Future<PageResultAdminUserResponse> listAdminUsers({ String role, String unitId, bool locked, int page, int pageSize }) async
    test('test listAdminUsers', () async {
      // TODO
    });

    // Update staff account
    //
    // Updates a staff account's fullName and (for TASK_ASSIGNEE) unitId. Username and role cannot be edited.
    //
    //Future<AdminUserResponse> updateAdminUser(String id, AdminUpdateUserRequest adminUpdateUserRequest) async
    test('test updateAdminUser', () async {
      // TODO
    });

  });
}
