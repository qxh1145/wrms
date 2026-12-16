//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_update_unit_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUpdateUnitRequest {
  /// Returns a new [AdminUpdateUnitRequest] instance.
  AdminUpdateUnitRequest({

     this.code,

     this.mode,

     this.name,

     this.unitType,
  });

      /// Unit code is immutable
  @JsonKey(
    
    name: r'code',
    required: false,
    includeIfNull: false,
  )


  final String? code;



  @JsonKey(
    
    name: r'mode',
    required: false,
    includeIfNull: false,
  unknownEnumValue: AdminUpdateUnitRequestModeEnum.unknownDefaultOpenApi,
  )


  final AdminUpdateUnitRequestModeEnum? mode;



  @JsonKey(
    
    name: r'name',
    required: false,
    includeIfNull: false,
  )


  final String? name;



  @JsonKey(
    
    name: r'unitType',
    required: false,
    includeIfNull: false,
  unknownEnumValue: AdminUpdateUnitRequestUnitTypeEnum.unknownDefaultOpenApi,
  )


  final AdminUpdateUnitRequestUnitTypeEnum? unitType;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUpdateUnitRequest &&
      other.code == code &&
      other.mode == mode &&
      other.name == name &&
      other.unitType == unitType;

    @override
    int get hashCode =>
        (code == null ? 0 : code.hashCode) +
        (mode == null ? 0 : mode.hashCode) +
        (name == null ? 0 : name.hashCode) +
        (unitType == null ? 0 : unitType.hashCode);

  factory AdminUpdateUnitRequest.fromJson(Map<String, dynamic> json) => _$AdminUpdateUnitRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUpdateUnitRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum AdminUpdateUnitRequestModeEnum {
@JsonValue(r'IN_SYSTEM')
IN_SYSTEM(r'IN_SYSTEM'),
@JsonValue(r'EXTERNAL')
EXTERNAL(r'EXTERNAL'),
@JsonValue(r'unknown_default_open_api')
unknownDefaultOpenApi(r'unknown_default_open_api');

const AdminUpdateUnitRequestModeEnum(this.value);

final String value;

@override
String toString() => value;
}


enum AdminUpdateUnitRequestUnitTypeEnum {
@JsonValue(r'SPECIALIZED_DEPARTMENT')
SPECIALIZED_DEPARTMENT(r'SPECIALIZED_DEPARTMENT'),
@JsonValue(r'PUBLIC_SERVICE_UNIT')
PUBLIC_SERVICE_UNIT(r'PUBLIC_SERVICE_UNIT'),
@JsonValue(r'EXTERNAL_AGENCY')
EXTERNAL_AGENCY(r'EXTERNAL_AGENCY'),
@JsonValue(r'unknown_default_open_api')
unknownDefaultOpenApi(r'unknown_default_open_api');

const AdminUpdateUnitRequestUnitTypeEnum(this.value);

final String value;

@override
String toString() => value;
}


