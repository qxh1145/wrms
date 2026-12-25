//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_update_domain_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUpdateDomainRequest {
  /// Returns a new [AdminUpdateDomainRequest] instance.
  AdminUpdateDomainRequest({

     this.code,

     this.name,
  });

      /// Domain code is immutable
  @JsonKey(
    
    name: r'code',
    required: false,
    includeIfNull: false,
  )


  final String? code;



  @JsonKey(
    
    name: r'name',
    required: false,
    includeIfNull: false,
  )


  final String? name;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUpdateDomainRequest &&
      other.code == code &&
      other.name == name;

    @override
    int get hashCode =>
        (code == null ? 0 : code.hashCode) +
        (name == null ? 0 : name.hashCode);

  factory AdminUpdateDomainRequest.fromJson(Map<String, dynamic> json) => _$AdminUpdateDomainRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUpdateDomainRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

