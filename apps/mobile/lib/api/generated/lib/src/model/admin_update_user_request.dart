//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_update_user_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUpdateUserRequest {
  /// Returns a new [AdminUpdateUserRequest] instance.
  AdminUpdateUserRequest({

    required  this.fullName,

     this.position,

     this.unitId,
  });

      /// Updated staff display full name
  @JsonKey(
    
    name: r'fullName',
    required: true,
    includeIfNull: false,
  )


  final String fullName;



      /// Updated staff job title / position
  @JsonKey(
    
    name: r'position',
    required: false,
    includeIfNull: false,
  )


  final String? position;



      /// Updated processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)
  @JsonKey(
    
    name: r'unitId',
    required: false,
    includeIfNull: false,
  )


  final String? unitId;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUpdateUserRequest &&
      other.fullName == fullName &&
      other.position == position &&
      other.unitId == unitId;

    @override
    int get hashCode =>
        fullName.hashCode +
        (position == null ? 0 : position.hashCode) +
        (unitId == null ? 0 : unitId.hashCode);

  factory AdminUpdateUserRequest.fromJson(Map<String, dynamic> json) => _$AdminUpdateUserRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUpdateUserRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

