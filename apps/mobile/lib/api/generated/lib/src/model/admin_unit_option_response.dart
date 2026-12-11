//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/unit_mode.dart';
import 'package:cfrms_api/src/model/unit_type.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_unit_option_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUnitOptionResponse {
  /// Returns a new [AdminUnitOptionResponse] instance.
  AdminUnitOptionResponse({

    required  this.code,

    required  this.id,

    required  this.mode,

    required  this.name,

    required  this.unitType,
  });

  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'id',
    required: true,
    includeIfNull: false,
  )


  final String id;



  @JsonKey(
    
    name: r'mode',
    required: true,
    includeIfNull: false,
  unknownEnumValue: UnitMode.unknownDefaultOpenApi,
  )


  final UnitMode mode;



  @JsonKey(
    
    name: r'name',
    required: true,
    includeIfNull: false,
  )


  final String name;



  @JsonKey(
    
    name: r'unitType',
    required: true,
    includeIfNull: false,
  unknownEnumValue: UnitType.unknownDefaultOpenApi,
  )


  final UnitType unitType;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUnitOptionResponse &&
      other.code == code &&
      other.id == id &&
      other.mode == mode &&
      other.name == name &&
      other.unitType == unitType;

    @override
    int get hashCode =>
        code.hashCode +
        id.hashCode +
        mode.hashCode +
        name.hashCode +
        unitType.hashCode;

  factory AdminUnitOptionResponse.fromJson(Map<String, dynamic> json) => _$AdminUnitOptionResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUnitOptionResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

