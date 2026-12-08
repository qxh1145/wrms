//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resident_category_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ResidentCategoryItem {
  /// Returns a new [ResidentCategoryItem] instance.
  ResidentCategoryItem({

    required  this.code,

    required  this.id,

    required  this.name,
  });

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





    @override
    bool operator ==(Object other) => identical(this, other) || other is ResidentCategoryItem &&
      other.code == code &&
      other.id == id &&
      other.name == name;

    @override
    int get hashCode =>
        code.hashCode +
        id.hashCode +
        name.hashCode;

  factory ResidentCategoryItem.fromJson(Map<String, dynamic> json) => _$ResidentCategoryItemFromJson(json);

  Map<String, dynamic> toJson() => _$ResidentCategoryItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

