//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/me_response.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'zalo_login_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ZaloLoginResponse {
  /// Returns a new [ZaloLoginResponse] instance.
  ZaloLoginResponse({

    required  this.expiresAt,

    required  this.token,

    required  this.user,
  });

  @JsonKey(
    
    name: r'expiresAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime expiresAt;



  @JsonKey(
    
    name: r'token',
    required: true,
    includeIfNull: false,
  )


  final String token;



  @JsonKey(
    
    name: r'user',
    required: true,
    includeIfNull: false,
  )


  final MeResponse user;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ZaloLoginResponse &&
      other.expiresAt == expiresAt &&
      other.token == token &&
      other.user == user;

    @override
    int get hashCode =>
        expiresAt.hashCode +
        token.hashCode +
        user.hashCode;

  factory ZaloLoginResponse.fromJson(Map<String, dynamic> json) => _$ZaloLoginResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ZaloLoginResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

