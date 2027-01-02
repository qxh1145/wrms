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

    // Remove current account avatar
    //
    // Detaches the current avatar for staff roles so the unattached image can expire and be cleaned up.
    //
    //Future<MeResponse> deleteMyAvatar() async
    test('test deleteMyAvatar', () async {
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

    // Update current account profile
    //
    // Updates editable profile fields for the active session. Staff may update fullName, yearOfBirth, phone, and email; RESIDENT may only update fullName.
    //
    //Future<MeResponse> updateMe(UpdateMeRequest updateMeRequest) async
    test('test updateMe', () async {
      // TODO
    });

    // Upload current account avatar
    //
    // Validates, strips metadata, stores, and attaches an avatar image for staff roles.
    //
    //Future<MeResponse> uploadMyAvatar(MultipartFile file) async
    test('test uploadMyAvatar', () async {
      // TODO
    });

  });
}
