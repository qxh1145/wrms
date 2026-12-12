//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_unit_option_response.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_units_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUnitsResponse {
  /// Returns a new [AdminUnitsResponse] instance.
  AdminUnitsResponse({

    required  this.items,
  });

  @JsonKey(
    
    name: r'items',
    required: true,
    includeIfNull: false,
  )


  final List<AdminUnitOptionResponse> items;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUnitsResponse &&
      other.items == items;

    @override
    int get hashCode =>
        items.hashCode;

  factory AdminUnitsResponse.fromJson(Map<String, dynamic> json) => _$AdminUnitsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUnitsResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

