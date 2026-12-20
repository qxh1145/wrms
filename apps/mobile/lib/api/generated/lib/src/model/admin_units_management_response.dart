//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_unit_management_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_units_management_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUnitsManagementResponse {
  /// Returns a new [AdminUnitsManagementResponse] instance.
  AdminUnitsManagementResponse({

    required  this.items,
  });

  @JsonKey(
    
    name: r'items',
    required: true,
    includeIfNull: false,
  )


  final List<AdminUnitManagementItem> items;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUnitsManagementResponse &&
      other.items == items;

    @override
    int get hashCode =>
        items.hashCode;

  factory AdminUnitsManagementResponse.fromJson(Map<String, dynamic> json) => _$AdminUnitsManagementResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUnitsManagementResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

