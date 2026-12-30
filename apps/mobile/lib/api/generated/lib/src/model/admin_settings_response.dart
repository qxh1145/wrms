//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_setting_item_response.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_settings_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminSettingsResponse {
  /// Returns a new [AdminSettingsResponse] instance.
  AdminSettingsResponse({

    required  this.items,
  });

  @JsonKey(
    
    name: r'items',
    required: true,
    includeIfNull: false,
  )


  final List<AdminSettingItemResponse> items;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminSettingsResponse &&
      other.items == items;

    @override
    int get hashCode =>
        items.hashCode;

  factory AdminSettingsResponse.fromJson(Map<String, dynamic> json) => _$AdminSettingsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminSettingsResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

