//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_update_setting_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUpdateSettingRequest {
  /// Returns a new [AdminUpdateSettingRequest] instance.
  AdminUpdateSettingRequest({

    required  this.value,
  });

  @JsonKey(
    
    name: r'value',
    required: true,
    includeIfNull: false,
  )


  final String value;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUpdateSettingRequest &&
      other.value == value;

    @override
    int get hashCode =>
        value.hashCode;

  factory AdminUpdateSettingRequest.fromJson(Map<String, dynamic> json) => _$AdminUpdateSettingRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUpdateSettingRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

