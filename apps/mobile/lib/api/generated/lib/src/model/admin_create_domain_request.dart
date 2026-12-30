//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_create_domain_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminCreateDomainRequest {
  /// Returns a new [AdminCreateDomainRequest] instance.
  AdminCreateDomainRequest({

    required  this.code,

    required  this.name,
  });

      /// Unique domain code, immutable after creation
  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'name',
    required: true,
    includeIfNull: false,
  )


  final String name;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminCreateDomainRequest &&
      other.code == code &&
      other.name == name;

    @override
    int get hashCode =>
        code.hashCode +
        name.hashCode;

  factory AdminCreateDomainRequest.fromJson(Map<String, dynamic> json) => _$AdminCreateDomainRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminCreateDomainRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

