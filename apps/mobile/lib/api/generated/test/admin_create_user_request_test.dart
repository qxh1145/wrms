import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';

// tests for AdminCreateUserRequest
void main() {
  final AdminCreateUserRequest? instance = /* AdminCreateUserRequest(...) */ null;
  // TODO add properties to the entity

  group(AdminCreateUserRequest, () {
    // Staff display full name
    // String fullName
    test('to test the property `fullName`', () async {
      // TODO
    });

    // Initial password (minimum 8 characters); user must change it on first login
    // String initialPassword
    test('to test the property `initialPassword`', () async {
      // TODO
    });

    // Optional staff job title / position
    // String position
    test('to test the property `position`', () async {
      // TODO
    });

    // Role role
    test('to test the property `role`', () async {
      // TODO
    });

    // Processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)
    // String unitId
    test('to test the property `unitId`', () async {
      // TODO
    });

    // Unique staff username (3-50 chars: letters, digits, ., _, -)
    // String username
    test('to test the property `username`', () async {
      // TODO
    });

  });
}
