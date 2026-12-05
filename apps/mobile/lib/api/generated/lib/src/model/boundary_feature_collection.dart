//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/boundary_feature.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'boundary_feature_collection.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class BoundaryFeatureCollection {
  /// Returns a new [BoundaryFeatureCollection] instance.
  BoundaryFeatureCollection({

    required  this.features,

    required  this.type,
  });

  @JsonKey(
    
    name: r'features',
    required: true,
    includeIfNull: false,
  )


  final List<BoundaryFeature> features;



  @JsonKey(
    
    name: r'type',
    required: true,
    includeIfNull: false,
  )


  final String type;





    @override
    bool operator ==(Object other) => identical(this, other) || other is BoundaryFeatureCollection &&
      other.features == features &&
      other.type == type;

    @override
    int get hashCode =>
        features.hashCode +
        type.hashCode;

  factory BoundaryFeatureCollection.fromJson(Map<String, dynamic> json) => _$BoundaryFeatureCollectionFromJson(json);

  Map<String, dynamic> toJson() => _$BoundaryFeatureCollectionToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

