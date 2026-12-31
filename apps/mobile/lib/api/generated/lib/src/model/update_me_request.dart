//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'update_me_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpdateMeRequest {
  /// Returns a new [UpdateMeRequest] instance.
  UpdateMeRequest({

     this.email,

    required  this.fullName,

     this.phone,

     this.yearOfBirth,
  });

      /// Contact email address (staff only; rejected for RESIDENT)
  @JsonKey(
    
    name: r'email',
    required: false,
    includeIfNull: false,
  )


  final String? email;



      /// Display full name
  @JsonKey(
    
    name: r'fullName',
    required: true,
    includeIfNull: false,
  )


  final String fullName;



      /// Contact phone number (staff only; rejected for RESIDENT)
  @JsonKey(
    
    name: r'phone',
    required: false,
    includeIfNull: false,
  )


  final String? phone;



      /// Year of birth (staff only; rejected for RESIDENT)
          // minimum: 1900
  @JsonKey(
    
    name: r'yearOfBirth',
    required: false,
    includeIfNull: false,
  )


  final int? yearOfBirth;





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpdateMeRequest &&
      other.email == email &&
      other.fullName == fullName &&
      other.phone == phone &&
      other.yearOfBirth == yearOfBirth;

    @override
    int get hashCode =>
        (email == null ? 0 : email.hashCode) +
        fullName.hashCode +
        (phone == null ? 0 : phone.hashCode) +
        (yearOfBirth == null ? 0 : yearOfBirth.hashCode);

  factory UpdateMeRequest.fromJson(Map<String, dynamic> json) => _$UpdateMeRequestFromJson(json);

  Map<String, dynamic> toJson() => _$UpdateMeRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

