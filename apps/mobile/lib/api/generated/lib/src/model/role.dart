//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Fixed system role
enum Role {
  @JsonValue(r'RESIDENT')
  RESIDENT(r'RESIDENT'),
  @JsonValue(r'TASK_ASSIGNEE')
  TASK_ASSIGNEE(r'TASK_ASSIGNEE'),
  @JsonValue(r'WARD_OFFICER')
  WARD_OFFICER(r'WARD_OFFICER'),
  @JsonValue(r'WARD_LEADER')
  WARD_LEADER(r'WARD_LEADER'),
  @JsonValue(r'ADMIN')
  ADMIN(r'ADMIN'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const Role(this.value);

  final String value;

  @override
  String toString() => value;
}
