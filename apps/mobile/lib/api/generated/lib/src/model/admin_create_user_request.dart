//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/role.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_create_user_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminCreateUserRequest {
  /// Returns a new [AdminCreateUserRequest] instance.
  AdminCreateUserRequest({

    required  this.fullName,

    required  this.initialPassword,

     this.position,

    required  this.role,

     this.unitId,

    required  this.username,
  });

      /// Staff display full name
  @JsonKey(
    
    name: r'fullName',
    required: true,
    includeIfNull: false,
  )


  final String fullName;



      /// Initial password (minimum 8 characters); user must change it on first login
  @JsonKey(
    
    name: r'initialPassword',
    required: true,
    includeIfNull: false,
  )


  final String initialPassword;



      /// Optional staff job title / position
  @JsonKey(
    
    name: r'position',
    required: false,
    includeIfNull: false,
  )


  final String? position;



  @JsonKey(
    
    name: r'role',
    required: true,
    includeIfNull: false,
  unknownEnumValue: Role.unknownDefaultOpenApi,
  )


  final Role role;



      /// Processing unit ID (required for TASK_ASSIGNEE, must be null for other roles)
  @JsonKey(
    
    name: r'unitId',
    required: false,
    includeIfNull: false,
  )


  final String? unitId;



      /// Unique staff username (3-50 chars: letters, digits, ., _, -)
  @JsonKey(
    
    name: r'username',
    required: true,
    includeIfNull: false,
  )


  final String username;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminCreateUserRequest &&
      other.fullName == fullName &&
      other.initialPassword == initialPassword &&
      other.position == position &&
      other.role == role &&
      other.unitId == unitId &&
      other.username == username;

    @override
    int get hashCode =>
        fullName.hashCode +
        initialPassword.hashCode +
        (position == null ? 0 : position.hashCode) +
        role.hashCode +
        (unitId == null ? 0 : unitId.hashCode) +
        username.hashCode;

  factory AdminCreateUserRequest.fromJson(Map<String, dynamic> json) => _$AdminCreateUserRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminCreateUserRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

