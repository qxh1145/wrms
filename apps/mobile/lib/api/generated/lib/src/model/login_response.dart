//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/role.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'login_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class LoginResponse {
  /// Returns a new [LoginResponse] instance.
  LoginResponse({

    required  this.fullName,

    required  this.id,

    required  this.mustChangePassword,

    required  this.role,

     this.token,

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
    
    name: r'role',
    required: true,
    includeIfNull: false,
  unknownEnumValue: Role.unknownDefaultOpenApi,
  )


  final Role role;



      /// Opaque Bearer session token for mobile; omitted for web cookie sessions
  @JsonKey(
    
    name: r'token',
    required: false,
    includeIfNull: false,
  )


  final String? token;



  @JsonKey(
    
    name: r'username',
    required: true,
    includeIfNull: true,
  )


  final String? username;





    @override
    bool operator ==(Object other) => identical(this, other) || other is LoginResponse &&
      other.fullName == fullName &&
      other.id == id &&
      other.mustChangePassword == mustChangePassword &&
      other.role == role &&
      other.token == token &&
      other.username == username;

    @override
    int get hashCode =>
        (fullName == null ? 0 : fullName.hashCode) +
        id.hashCode +
        mustChangePassword.hashCode +
        role.hashCode +
        (token == null ? 0 : token.hashCode) +
        (username == null ? 0 : username.hashCode);

  factory LoginResponse.fromJson(Map<String, dynamic> json) => _$LoginResponseFromJson(json);

  Map<String, dynamic> toJson() => _$LoginResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

