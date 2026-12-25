//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_category_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_domain_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminDomainItem {
  /// Returns a new [AdminDomainItem] instance.
  AdminDomainItem({

    required  this.categories,

    required  this.code,

    required  this.hiddenAt,

    required  this.id,

    required  this.name,

    required  this.pilot,
  });

  @JsonKey(
    
    name: r'categories',
    required: true,
    includeIfNull: false,
  )


  final List<AdminCategoryItem> categories;



  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



  @JsonKey(
    
    name: r'hiddenAt',
    required: true,
    includeIfNull: true,
  )


  final DateTime? hiddenAt;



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



      /// Domain is the configured pilot domain
  @JsonKey(
    
    name: r'pilot',
    required: true,
    includeIfNull: false,
  )


  final bool pilot;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminDomainItem &&
      other.categories == categories &&
      other.code == code &&
      other.hiddenAt == hiddenAt &&
      other.id == id &&
      other.name == name &&
      other.pilot == pilot;

    @override
    int get hashCode =>
        categories.hashCode +
        code.hashCode +
        (hiddenAt == null ? 0 : hiddenAt.hashCode) +
        id.hashCode +
        name.hashCode +
        pilot.hashCode;

  factory AdminDomainItem.fromJson(Map<String, dynamic> json) => _$AdminDomainItemFromJson(json);

  Map<String, dynamic> toJson() => _$AdminDomainItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

