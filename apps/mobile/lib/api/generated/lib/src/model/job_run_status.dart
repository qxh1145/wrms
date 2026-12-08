//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Execution outcome of a background job run
enum JobRunStatus {
  @JsonValue(r'SUCCEEDED')
  SUCCEEDED(r'SUCCEEDED'),
  @JsonValue(r'FAILED')
  FAILED(r'FAILED'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const JobRunStatus(this.value);

  final String value;

  @override
  String toString() => value;
}
