//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_consent_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentConsentResponse {
  /// Returns a new [ResidentConsentResponse] instance.
  ResidentConsentResponse({

    required  this.consented,

     this.consentedAt,

    required  this.content,

    required  this.version,
  });

      /// Whether the authenticated resident has accepted the active version
  @JsonKey(
    
    name: r'consented',
    required: true,
    includeIfNull: false,
  )


  final bool consented;



      /// UTC timestamp when the resident accepted the active version, or null if not yet accepted
  @JsonKey(
    
    name: r'consentedAt',
    required: false,
    includeIfNull: false,
  )


  final DateTime? consentedAt;



      /// Active consent content configured in system settings
  @JsonKey(
    
    name: r'content',
    required: true,
    includeIfNull: false,
  )


  final String content;



      /// Active consent text version
  @JsonKey(
    
    name: r'version',
    required: true,
    includeIfNull: false,
  )


  final int version;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentConsentResponse &&
      other.consented == consented &&
      other.consentedAt == consentedAt &&
      other.content == content &&
      other.version == version;

    @override
    int get hashCode =>
        consented.hashCode +
        (consentedAt == null ? 0 : consentedAt.hashCode) +
        content.hashCode +
        version.hashCode;

  factory ResidentConsentResponse.fromJson(Map<String, dynamic> json) => _$ResidentConsentResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentConsentResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

