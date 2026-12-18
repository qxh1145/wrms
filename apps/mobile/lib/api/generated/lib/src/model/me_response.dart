//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/role.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'me_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MeResponse {
  /// Returns a new [MeResponse] instance.
  MeResponse({

    required  this.fullName,

    required  this.id,

    required  this.mustChangePassword,

    required  this.registeredAt,

    required  this.role,

    required  this.username,
  });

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
    
    name: r'mustChangePassword',
    required: true,
    includeIfNull: false,
  )


  final bool mustChangePassword;



  @JsonKey(
    
    name: r'registeredAt',
    required: true,
    includeIfNull: true,
  )


  final DateTime? registeredAt;



  @JsonKey(
    
    name: r'role',
    required: true,
    includeIfNull: false,
  unknownEnumValue: Role.unknownDefaultOpenApi,
  )


  final Role role;



  @JsonKey(
    
    name: r'username',
    required: true,
    includeIfNull: true,
  )


  final String? username;





    @override
    bool operator ==(Object other) => identical(this, other) || other is MeResponse &&
      other.fullName == fullName &&
      other.id == id &&
      other.mustChangePassword == mustChangePassword &&
      other.registeredAt == registeredAt &&
      other.role == role &&
      other.username == username;

    @override
    int get hashCode =>
        (fullName == null ? 0 : fullName.hashCode) +
        id.hashCode +
        mustChangePassword.hashCode +
        (registeredAt == null ? 0 : registeredAt.hashCode) +
        role.hashCode +
        (username == null ? 0 : username.hashCode);

  factory MeResponse.fromJson(Map<String, dynamic> json) => _$MeResponseFromJson(json);

  Map<String, dynamic> toJson() => _$MeResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

