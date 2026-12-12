//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Classification of processing units
enum UnitType {
  @JsonValue(r'SPECIALIZED_DEPARTMENT')
  SPECIALIZED_DEPARTMENT(r'SPECIALIZED_DEPARTMENT'),
  @JsonValue(r'PUBLIC_SERVICE_UNIT')
  PUBLIC_SERVICE_UNIT(r'PUBLIC_SERVICE_UNIT'),
  @JsonValue(r'EXTERNAL_AGENCY')
  EXTERNAL_AGENCY(r'EXTERNAL_AGENCY'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const UnitType(this.value);

  final String value;

  @override
  String toString() => value;
}
