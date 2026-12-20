//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/unit_mode.dart';
import 'package:cfrms_api/src/model/unit_type.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_unit_management_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUnitManagementItem {
  /// Returns a new [AdminUnitManagementItem] instance.
  AdminUnitManagementItem({

    required  this.assigneeCount,

    required  this.code,

    required  this.hiddenAt,

    required  this.id,

    required  this.mode,

    required  this.name,

    required  this.unitType,

    required  this.unlockedAssigneeCount,
  });

          // minimum: 0
  @JsonKey(
    
    name: r'assigneeCount',
    required: true,
    includeIfNull: false,
  )


  final int assigneeCount;



  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'hiddenAt',
    required: true,
    includeIfNull: true,
  )


  final DateTime? hiddenAt;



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



          // minimum: 0
  @JsonKey(
    
    name: r'unlockedAssigneeCount',
    required: true,
    includeIfNull: false,
  )


  final int unlockedAssigneeCount;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUnitManagementItem &&
      other.assigneeCount == assigneeCount &&
      other.code == code &&
      other.hiddenAt == hiddenAt &&
      other.id == id &&
      other.mode == mode &&
      other.name == name &&
      other.unitType == unitType &&
      other.unlockedAssigneeCount == unlockedAssigneeCount;

    @override
    int get hashCode =>
        assigneeCount.hashCode +
        code.hashCode +
        (hiddenAt == null ? 0 : hiddenAt.hashCode) +
        id.hashCode +
        mode.hashCode +
        name.hashCode +
        unitType.hashCode +
        unlockedAssigneeCount.hashCode;

  factory AdminUnitManagementItem.fromJson(Map<String, dynamic> json) => _$AdminUnitManagementItemFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUnitManagementItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

