//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/setting_value_type.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_setting_item_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminSettingItemResponse {
  /// Returns a new [AdminSettingItemResponse] instance.
  AdminSettingItemResponse({

    required  this.key,

    required  this.updatedAt,

    required  this.value,

    required  this.valueType,
  });

  @JsonKey(
    
    name: r'key',
    required: true,
    includeIfNull: false,
  )


  final String key;



  @JsonKey(
    
    name: r'updatedAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime updatedAt;



  @JsonKey(
    
    name: r'value',
    required: true,
    includeIfNull: false,
  )


  final String value;



  @JsonKey(
    
    name: r'valueType',
    required: true,
    includeIfNull: false,
  unknownEnumValue: SettingValueType.unknownDefaultOpenApi,
  )


  final SettingValueType valueType;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminSettingItemResponse &&
      other.key == key &&
      other.updatedAt == updatedAt &&
      other.value == value &&
      other.valueType == valueType;

    @override
    int get hashCode =>
        key.hashCode +
        updatedAt.hashCode +
        value.hashCode +
        valueType.hashCode;

  factory AdminSettingItemResponse.fromJson(Map<String, dynamic> json) => _$AdminSettingItemResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminSettingItemResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

