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
  DOWN(r'DOWN');

  const HealthStatus(this.value);

  final String value;

  @override
  String toString() => value;
}
