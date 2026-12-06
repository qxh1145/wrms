//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'boundary_properties.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class BoundaryProperties {
  /// Returns a new [BoundaryProperties] instance.
  BoundaryProperties({

    required  this.areaCode,

    required  this.name,
  });

  @JsonKey(
    
    name: r'areaCode',
    required: true,
    includeIfNull: false,
  )


  final String areaCode;



  @JsonKey(
    
    name: r'name',
    required: true,
    includeIfNull: false,
  )


  final String name;





    @override
    bool operator ==(Object other) => identical(this, other) || other is BoundaryProperties &&
      other.areaCode == areaCode &&
      other.name == name;

    @override
    int get hashCode =>
        areaCode.hashCode +
        name.hashCode;

  factory BoundaryProperties.fromJson(Map<String, dynamic> json) => _$BoundaryPropertiesFromJson(json);

  Map<String, dynamic> toJson() => _$BoundaryPropertiesToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

