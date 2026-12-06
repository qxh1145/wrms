//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/boundary_geometry.dart';
import 'package:cfrms_api/src/model/boundary_properties.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'boundary_feature.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class BoundaryFeature {
  /// Returns a new [BoundaryFeature] instance.
  BoundaryFeature({

    required  this.geometry,

    required  this.properties,

    required  this.type,
  });

  @JsonKey(
    
    name: r'geometry',
    required: true,
    includeIfNull: false,
  )


  final BoundaryGeometry geometry;



  @JsonKey(
    
    name: r'properties',
    required: true,
    includeIfNull: false,
  )


  final BoundaryProperties properties;



  @JsonKey(
    
    name: r'type',
    required: true,
    includeIfNull: false,
  )


  final String type;





    @override
    bool operator ==(Object other) => identical(this, other) || other is BoundaryFeature &&
      other.geometry == geometry &&
      other.properties == properties &&
      other.type == type;

    @override
    int get hashCode =>
        geometry.hashCode +
        properties.hashCode +
        type.hashCode;

  factory BoundaryFeature.fromJson(Map<String, dynamic> json) => _$BoundaryFeatureFromJson(json);

  Map<String, dynamic> toJson() => _$BoundaryFeatureToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

