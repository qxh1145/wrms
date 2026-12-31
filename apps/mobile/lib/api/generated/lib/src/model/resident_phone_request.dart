//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_phone_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentPhoneRequest {
  /// Returns a new [ResidentPhoneRequest] instance.
  ResidentPhoneRequest({

     this.accessToken,

     this.phone,

     this.phoneToken,
  });

  @JsonKey(
    
    name: r'accessToken',
    required: false,
    includeIfNull: false,
  )


  final String? accessToken;



  @JsonKey(
    
    name: r'phone',
    required: false,
    includeIfNull: false,
  )


  final String? phone;



  @JsonKey(
    
    name: r'phoneToken',
    required: false,
    includeIfNull: false,
  )


  final String? phoneToken;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentPhoneRequest &&
      other.accessToken == accessToken &&
      other.phone == phone &&
      other.phoneToken == phoneToken;

    @override
    int get hashCode =>
        (accessToken == null ? 0 : accessToken.hashCode) +
        (phone == null ? 0 : phone.hashCode) +
        (phoneToken == null ? 0 : phoneToken.hashCode);

  factory ResidentPhoneRequest.fromJson(Map<String, dynamic> json) => _$ResidentPhoneRequestFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentPhoneRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

