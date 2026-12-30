//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'zalo_login_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ZaloLoginRequest {
  /// Returns a new [ZaloLoginRequest] instance.
  ZaloLoginRequest({

    required  this.accessToken,
  });

  @JsonKey(
    
    name: r'accessToken',
    required: true,
    includeIfNull: false,
  )


  final String accessToken;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ZaloLoginRequest &&
      other.accessToken == accessToken;

    @override
    int get hashCode =>
        accessToken.hashCode;

  factory ZaloLoginRequest.fromJson(Map<String, dynamic> json) => _$ZaloLoginRequestFromJson(json);

  Map<String, dynamic> toJson() => _$ZaloLoginRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

