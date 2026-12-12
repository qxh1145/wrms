//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Dispatch mode for processing units
enum UnitMode {
  @JsonValue(r'IN_SYSTEM')
  IN_SYSTEM(r'IN_SYSTEM'),
  @JsonValue(r'EXTERNAL')
  EXTERNAL(r'EXTERNAL'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const UnitMode(this.value);

  final String value;

  @override
  String toString() => value;
}
