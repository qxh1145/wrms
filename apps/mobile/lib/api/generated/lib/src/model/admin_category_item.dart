//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_category_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminCategoryItem {
  /// Returns a new [AdminCategoryItem] instance.
  AdminCategoryItem({

    required  this.code,

    required  this.hiddenAt,

    required  this.id,

    required  this.name,
  });

  @JsonKey(
    
    name: r'code',
    required: true,
    includeIfNull: false,
  )


  final String code;



      /// Set only when the category itself is hidden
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





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminCategoryItem &&
      other.code == code &&
      other.hiddenAt == hiddenAt &&
      other.id == id &&
      other.name == name;

    @override
    int get hashCode =>
        code.hashCode +
        (hiddenAt == null ? 0 : hiddenAt.hashCode) +
        id.hashCode +
        name.hashCode;

  factory AdminCategoryItem.fromJson(Map<String, dynamic> json) => _$AdminCategoryItemFromJson(json);

  Map<String, dynamic> toJson() => _$AdminCategoryItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

