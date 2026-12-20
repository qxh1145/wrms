//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_unit_member_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUnitMemberResponse {
  /// Returns a new [AdminUnitMemberResponse] instance.
  AdminUnitMemberResponse({

    required  this.fullName,

    required  this.locked,

    required  this.username,
  });

  @JsonKey(
    
    name: r'fullName',
    required: true,
    includeIfNull: true,
  )


  final String? fullName;



  @JsonKey(
    
    name: r'locked',
    required: true,
    includeIfNull: false,
  )


  final bool locked;



  @JsonKey(
    
    name: r'username',
    required: true,
    includeIfNull: true,
  )


  final String? username;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUnitMemberResponse &&
      other.fullName == fullName &&
      other.locked == locked &&
      other.username == username;

    @override
    int get hashCode =>
        (fullName == null ? 0 : fullName.hashCode) +
        locked.hashCode +
        (username == null ? 0 : username.hashCode);

  factory AdminUnitMemberResponse.fromJson(Map<String, dynamic> json) => _$AdminUnitMemberResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUnitMemberResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

