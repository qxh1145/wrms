//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/resident_domain_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_categories_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentCategoriesResponse {
  /// Returns a new [ResidentCategoriesResponse] instance.
  ResidentCategoriesResponse({

    required  this.domains,
  });

  @JsonKey(
    
    name: r'domains',
    required: true,
    includeIfNull: false,
  )


  final List<ResidentDomainItem> domains;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentCategoriesResponse &&
      other.domains == domains;

    @override
    int get hashCode =>
        domains.hashCode;

  factory ResidentCategoriesResponse.fromJson(Map<String, dynamic> json) => _$ResidentCategoriesResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentCategoriesResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

