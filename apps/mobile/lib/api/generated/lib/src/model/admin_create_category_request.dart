//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_create_category_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminCreateCategoryRequest {
  /// Returns a new [AdminCreateCategoryRequest] instance.
  AdminCreateCategoryRequest({

    required  this.domainId,

    required  this.name,
  });

  @JsonKey(
    
    name: r'domainId',
    required: true,
    includeIfNull: false,
  )


  final String domainId;



  @JsonKey(
    
    name: r'name',
    required: true,
    includeIfNull: false,
  )


  final String name;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminCreateCategoryRequest &&
      other.domainId == domainId &&
      other.name == name;

    @override
    int get hashCode =>
        domainId.hashCode +
        name.hashCode;

  factory AdminCreateCategoryRequest.fromJson(Map<String, dynamic> json) => _$AdminCreateCategoryRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminCreateCategoryRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

