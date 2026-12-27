//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:json_annotation/json_annotation.dart';

/// Domain history event type
enum HistoryEventType {
  @JsonValue(r'GROUP_CREATED')
  GROUP_CREATED(r'GROUP_CREATED'),
  @JsonValue(r'GROUP_STATE_CHANGED')
  GROUP_STATE_CHANGED(r'GROUP_STATE_CHANGED'),
  @JsonValue(r'CONFIG_SEEDED')
  CONFIG_SEEDED(r'CONFIG_SEEDED'),
  @JsonValue(r'ACCOUNT_ACTION')
  ACCOUNT_ACTION(r'ACCOUNT_ACTION'),
  @JsonValue(r'ACCOUNT_CREATED')
  ACCOUNT_CREATED(r'ACCOUNT_CREATED'),
  @JsonValue(r'ACCOUNT_UPDATED')
  ACCOUNT_UPDATED(r'ACCOUNT_UPDATED'),
  @JsonValue(r'ACCOUNT_LOCKED')
  ACCOUNT_LOCKED(r'ACCOUNT_LOCKED'),
  @JsonValue(r'ACCOUNT_UNLOCKED')
  ACCOUNT_UNLOCKED(r'ACCOUNT_UNLOCKED'),
  @JsonValue(r'ACCOUNT_PASSWORD_RESET')
  ACCOUNT_PASSWORD_RESET(r'ACCOUNT_PASSWORD_RESET'),
  @JsonValue(r'INITIAL_ADMIN_CREATED')
  INITIAL_ADMIN_CREATED(r'INITIAL_ADMIN_CREATED'),
  @JsonValue(r'UNIT_CONFIG_CHANGED')
  UNIT_CONFIG_CHANGED(r'UNIT_CONFIG_CHANGED'),
  @JsonValue(r'DOMAIN_CONFIG_CHANGED')
  DOMAIN_CONFIG_CHANGED(r'DOMAIN_CONFIG_CHANGED'),
  @JsonValue(r'CATEGORY_CONFIG_CHANGED')
  CATEGORY_CONFIG_CHANGED(r'CATEGORY_CONFIG_CHANGED'),
  @JsonValue(r'SETTING_CONFIG_CHANGED')
  SETTING_CONFIG_CHANGED(r'SETTING_CONFIG_CHANGED'),
  @JsonValue(r'unknown_default_open_api')
  unknownDefaultOpenApi(r'unknown_default_open_api');

  const HistoryEventType(this.value);

  final String value;

  @override
  String toString() => value;
}
