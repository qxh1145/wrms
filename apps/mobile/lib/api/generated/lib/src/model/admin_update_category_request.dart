//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_update_category_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminUpdateCategoryRequest {
  /// Returns a new [AdminUpdateCategoryRequest] instance.
  AdminUpdateCategoryRequest({

     this.domainId,

     this.name,
  });

      /// A category cannot move to another domain
  @JsonKey(
    
    name: r'domainId',
    required: false,
    includeIfNull: false,
  )


  final String? domainId;



  @JsonKey(
    
    name: r'name',
    required: false,
    includeIfNull: false,
  )


  final String? name;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminUpdateCategoryRequest &&
      other.domainId == domainId &&
      other.name == name;

    @override
    int get hashCode =>
        (domainId == null ? 0 : domainId.hashCode) +
        (name == null ? 0 : name.hashCode);

  factory AdminUpdateCategoryRequest.fromJson(Map<String, dynamic> json) => _$AdminUpdateCategoryRequestFromJson(json);

  Map<String, dynamic> toJson() => _$AdminUpdateCategoryRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

