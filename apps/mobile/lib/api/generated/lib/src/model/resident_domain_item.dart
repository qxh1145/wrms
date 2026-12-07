//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/resident_category_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_domain_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentDomainItem {
  /// Returns a new [ResidentDomainItem] instance.
  ResidentDomainItem({

    required  this.categories,

    required  this.code,

    required  this.id,

    required  this.name,

    required  this.pilot,
  });

  @JsonKey(
    
    name: r'categories',
    required: true,
    includeIfNull: false,
  )


  final List<ResidentCategoryItem> categories;



  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'id',
    required: true,
    includeIfNull: false,
  )


  final String id;



  @JsonKey(
    
    name: r'name',
    required: true,
    includeIfNull: false,
  )


  final String name;



  @JsonKey(
    
    name: r'pilot',
    required: true,
    includeIfNull: false,
  )


  final bool pilot;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentDomainItem &&
      other.categories == categories &&
      other.code == code &&
      other.id == id &&
      other.name == name &&
      other.pilot == pilot;

    @override
    int get hashCode =>
        categories.hashCode +
        code.hashCode +
        id.hashCode +
        name.hashCode +
        pilot.hashCode;

  factory ResidentDomainItem.fromJson(Map<String, dynamic> json) => _$ResidentDomainItemFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentDomainItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

