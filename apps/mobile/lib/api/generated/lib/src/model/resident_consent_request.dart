//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_consent_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentConsentRequest {
  /// Returns a new [ResidentConsentRequest] instance.
  ResidentConsentRequest({

    required  this.version,
  });

      /// Consent version displayed to the resident
          // minimum: 1
  @JsonKey(
    
    name: r'version',
    required: true,
    includeIfNull: false,
  )


  final int version;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentConsentRequest &&
      other.version == version;

    @override
    int get hashCode =>
        version.hashCode;

  factory ResidentConsentRequest.fromJson(Map<String, dynamic> json) => _$ResidentConsentRequestFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentConsentRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

