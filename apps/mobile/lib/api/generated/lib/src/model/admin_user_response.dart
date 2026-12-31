//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/role.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_user_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUserResponse {
  /// Returns a new [AdminUserResponse] instance.
  AdminUserResponse({

    required  this.avatarUrl,

    required  this.email,

    required  this.fullName,

    required  this.id,

    required  this.locked,

    required  this.lockedAt,

    required  this.mustChangePassword,

    required  this.phone,

    required  this.position,

    required  this.role,

    required  this.unitCode,

    required  this.unitId,

    required  this.unitName,

    required  this.username,

    required  this.yearOfBirth,
  });

  @JsonKey(
    
    name: r'avatarUrl',
    required: true,
    includeIfNull: true,
  )


  final String? avatarUrl;



  @JsonKey(
    
    name: r'email',
    required: true,
    includeIfNull: true,
  )


  final String? email;



  @JsonKey(
    
    name: r'fullName',
    required: true,
    includeIfNull: true,
  )


  final String? fullName;



  @JsonKey(
    
    name: r'id',
    required: true,
    includeIfNull: false,
  )


  final String id;



  @JsonKey(
    
    name: r'locked',
    required: true,
    includeIfNull: false,
  )


  final bool locked;



  @JsonKey(
    
    name: r'lockedAt',
    required: true,
    includeIfNull: true,
  )


  final DateTime? lockedAt;



  @JsonKey(
    
    name: r'mustChangePassword',
    required: true,
    includeIfNull: false,
  )


  final bool mustChangePassword;



  @JsonKey(
    
    name: r'phone',
    required: true,
    includeIfNull: true,
  )


  final String? phone;



  @JsonKey(
    
    name: r'position',
    required: true,
    includeIfNull: true,
  )


  final String? position;



  @JsonKey(
    
    name: r'role',
    required: true,
    includeIfNull: false,
  unknownEnumValue: Role.unknownDefaultOpenApi,
  )


  final Role role;



  @JsonKey(
    
    name: r'unitCode',
    required: true,
    includeIfNull: true,
  )


  final String? unitCode;



  @JsonKey(
    
    name: r'unitId',
    required: true,
    includeIfNull: true,
  )


  final String? unitId;



  @JsonKey(
    
    name: r'unitName',
    required: true,
    includeIfNull: true,
  )


  final String? unitName;



  @JsonKey(
    
    name: r'username',
    required: true,
    includeIfNull: true,
  )


  final String? username;



  @JsonKey(
    
    name: r'yearOfBirth',
    required: true,
    includeIfNull: true,
  )


  final int? yearOfBirth;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUserResponse &&
      other.avatarUrl == avatarUrl &&
      other.email == email &&
      other.fullName == fullName &&
      other.id == id &&
      other.locked == locked &&
      other.lockedAt == lockedAt &&
      other.mustChangePassword == mustChangePassword &&
      other.phone == phone &&
      other.position == position &&
      other.role == role &&
      other.unitCode == unitCode &&
      other.unitId == unitId &&
      other.unitName == unitName &&
      other.username == username &&
      other.yearOfBirth == yearOfBirth;

    @override
    int get hashCode =>
        (avatarUrl == null ? 0 : avatarUrl.hashCode) +
        (email == null ? 0 : email.hashCode) +
        (fullName == null ? 0 : fullName.hashCode) +
        id.hashCode +
        locked.hashCode +
        (lockedAt == null ? 0 : lockedAt.hashCode) +
        mustChangePassword.hashCode +
        (phone == null ? 0 : phone.hashCode) +
        (position == null ? 0 : position.hashCode) +
        role.hashCode +
        (unitCode == null ? 0 : unitCode.hashCode) +
        (unitId == null ? 0 : unitId.hashCode) +
        (unitName == null ? 0 : unitName.hashCode) +
        (username == null ? 0 : username.hashCode) +
        (yearOfBirth == null ? 0 : yearOfBirth.hashCode);

  factory AdminUserResponse.fromJson(Map<String, dynamic> json) => _$AdminUserResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUserResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

