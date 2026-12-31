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

    // Lock staff account
    //
    // Locks a staff account, revokes all active sessions and push device tokens, and records an ACCOUNT_LOCKED history event.
    //
    //Future<AdminUserResponse> lockAdminUser(String id) async
    test('test lockAdminUser', () async {
      // TODO
    });

    // Reset staff account password
    //
    // Stores a new Argon2id password hash, forces password change on next login, clears failed login attempts and temporary lockout, revokes all active sessions, and records an ACCOUNT_PASSWORD_RESET history event.
    //
    //Future<AdminUserResponse> resetAdminUserPassword(String id, AdminResetPasswordRequest adminResetPasswordRequest) async
    test('test resetAdminUserPassword', () async {
      // TODO
    });

    // Unlock staff account
    //
    // Clears lockedAt on a locked staff account so it can sign in again with its existing password, and records an ACCOUNT_UNLOCKED history event.
    //
    //Future<AdminUserResponse> unlockAdminUser(String id) async
    test('test unlockAdminUser', () async {
      // TODO
    });

    // Update staff account
    //
    // Updates a staff account's fullName, position, and (for TASK_ASSIGNEE) unitId. Username, role, and self-service profile fields cannot be edited.
    //
    //Future<AdminUserResponse> updateAdminUser(String id, AdminUpdateUserRequest adminUpdateUserRequest) async
    test('test updateAdminUser', () async {
      // TODO
    });

  });
}
