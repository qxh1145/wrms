//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_phone_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentPhoneResponse {
  /// Returns a new [ResidentPhoneResponse] instance.
  ResidentPhoneResponse({

    required  this.phone,

    required  this.phoneVerified,

    required  this.registeredAt,
  });

  @JsonKey(
    
    name: r'phone',
    required: true,
    includeIfNull: false,
  )


  final String phone;



  @JsonKey(
    
    name: r'phoneVerified',
    required: true,
    includeIfNull: false,
  )


  final bool phoneVerified;



  @JsonKey(
    
    name: r'registeredAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime registeredAt;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentPhoneResponse &&
      other.phone == phone &&
      other.phoneVerified == phoneVerified &&
      other.registeredAt == registeredAt;

    @override
    int get hashCode =>
        phone.hashCode +
        phoneVerified.hashCode +
        registeredAt.hashCode;

  factory ResidentPhoneResponse.fromJson(Map<String, dynamic> json) => _$ResidentPhoneResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentPhoneResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

