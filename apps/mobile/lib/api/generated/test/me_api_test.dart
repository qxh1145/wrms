import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for MeApi
void main() {
  final instance = CfrmsApi().getMeApi();

  group(MeApi, () {
    // Change password
    //
    // Validates current password (counting wrong current passwords against the lockout counter), updates Argon2id hash, clears must_change_password, revokes other sessions, and rotates the current web session cookie.
    //
    //Future changePassword(ChangePasswordRequest changePasswordRequest) async
    test('test changePassword', () async {
      // TODO
    });

    // Get current account
    //
    // Returns identity, role, and forced password-change flag for the active session.
    //
    //Future<MeResponse> getMe() async
    test('test getMe', () async {
      // TODO
    });

  });
}
