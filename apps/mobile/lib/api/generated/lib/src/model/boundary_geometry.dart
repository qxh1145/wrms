//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'boundary_geometry.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class BoundaryGeometry {
  /// Returns a new [BoundaryGeometry] instance.
  BoundaryGeometry({

    required  this.coordinates,

    required  this.type,
  });

      /// GeoJSON coordinate rings (3D array for Polygon, 4D array for MultiPolygon)
  @JsonKey(
    
    name: r'coordinates',
    required: true,
    includeIfNull: false,
  )


  final List<Object> coordinates;



  @JsonKey(
    
    name: r'type',
    required: true,
    includeIfNull: false,
  unknownEnumValue: BoundaryGeometryTypeEnum.unknownDefaultOpenApi,
  )


  final BoundaryGeometryTypeEnum type;





    @override
    bool operator ==(Object other) => identical(this, other) || other is BoundaryGeometry &&
      other.coordinates == coordinates &&
      other.type == type;

    @override
    int get hashCode =>
        coordinates.hashCode +
        type.hashCode;

  factory BoundaryGeometry.fromJson(Map<String, dynamic> json) => _$BoundaryGeometryFromJson(json);

  Map<String, dynamic> toJson() => _$BoundaryGeometryToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum BoundaryGeometryTypeEnum {
@JsonValue(r'Polygon')
polygon(r'Polygon'),
@JsonValue(r'MultiPolygon')
multiPolygon(r'MultiPolygon'),
@JsonValue(r'unknown_default_open_api')
unknownDefaultOpenApi(r'unknown_default_open_api');

const BoundaryGeometryTypeEnum(this.value);

final String value;

@override
String toString() => value;
}


