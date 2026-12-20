//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Actor category that triggered a history event
enum HistoryActorType {
  @JsonValue(r'USER')
  USER(r'USER'),
  @JsonValue(r'SYSTEM')
  SYSTEM(r'SYSTEM'),
  @JsonValue(r'AI')
  AI(r'AI'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const HistoryActorType(this.value);

  final String value;

  @override
  String toString() => value;
}
