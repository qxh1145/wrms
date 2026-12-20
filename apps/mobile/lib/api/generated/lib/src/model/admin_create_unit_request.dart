//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_create_unit_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminCreateUnitRequest {
  /// Returns a new [AdminCreateUnitRequest] instance.
  AdminCreateUnitRequest({

    required  this.code,

    required  this.mode,

    required  this.name,

    required  this.unitType,
  });

      /// Unique unit code
  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'mode',
    required: true,
    includeIfNull: false,
  unknownEnumValue: AdminCreateUnitRequestModeEnum.unknownDefaultOpenApi,
  )


  final AdminCreateUnitRequestModeEnum mode;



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
  unknownEnumValue: AdminCreateUnitRequestUnitTypeEnum.unknownDefaultOpenApi,
  )


  final AdminCreateUnitRequestUnitTypeEnum unitType;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminCreateUnitRequest &&
      other.code == code &&
      other.mode == mode &&
      other.name == name &&
      other.unitType == unitType;

    @override
    int get hashCode =>
        code.hashCode +
        mode.hashCode +
        name.hashCode +
        unitType.hashCode;

  factory AdminCreateUnitRequest.fromJson(Map<String, dynamic> json) => _$AdminCreateUnitRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminCreateUnitRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum AdminCreateUnitRequestModeEnum {
@JsonValue(r'IN_SYSTEM')
IN_SYSTEM(r'IN_SYSTEM'),
@JsonValue(r'EXTERNAL')
EXTERNAL(r'EXTERNAL'),
@JsonValue(r'unknown_default_open_api')
unknownDefaultOpenApi(r'unknown_default_open_api');

const AdminCreateUnitRequestModeEnum(this.value);

final String value;

@override
String toString() => value;
}


enum AdminCreateUnitRequestUnitTypeEnum {
@JsonValue(r'SPECIALIZED_DEPARTMENT')
SPECIALIZED_DEPARTMENT(r'SPECIALIZED_DEPARTMENT'),
@JsonValue(r'PUBLIC_SERVICE_UNIT')
PUBLIC_SERVICE_UNIT(r'PUBLIC_SERVICE_UNIT'),
@JsonValue(r'EXTERNAL_AGENCY')
EXTERNAL_AGENCY(r'EXTERNAL_AGENCY'),
@JsonValue(r'unknown_default_open_api')
unknownDefaultOpenApi(r'unknown_default_open_api');

const AdminCreateUnitRequestUnitTypeEnum(this.value);

final String value;

@override
String toString() => value;
}


