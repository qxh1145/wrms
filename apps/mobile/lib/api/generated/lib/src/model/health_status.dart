//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Coarse health indicator
enum HealthStatus {
  @JsonValue(r'UP')
  UP(r'UP'),
  @JsonValue(r'DOWN')
  DOWN(r'DOWN'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const HealthStatus(this.value);

  final String value;

  @override
  String toString() => value;
}
