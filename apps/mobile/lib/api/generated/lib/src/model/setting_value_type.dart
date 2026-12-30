//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Typed storage format for system settings
enum SettingValueType {
  @JsonValue(r'STRING')
  STRING(r'STRING'),
  @JsonValue(r'INTEGER')
  INTEGER(r'INTEGER'),
  @JsonValue(r'BOOLEAN')
  BOOLEAN(r'BOOLEAN'),
  @JsonValue(r'JSON')
  JSON(r'JSON'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const SettingValueType(this.value);

  final String value;

  @override
  String toString() => value;
}
