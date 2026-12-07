//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/health_status.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'health_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class HealthResponse {
  /// Returns a new [HealthResponse] instance.
  HealthResponse({

    required  this.ai,

    required  this.db,

    required  this.status,
  });

  @JsonKey(
    
    name: r'ai',
    required: true,
    includeIfNull: false,
  unknownEnumValue: HealthStatus.unknownDefaultOpenApi,
  )


  final HealthStatus ai;



  @JsonKey(
    
    name: r'db',
    required: true,
    includeIfNull: false,
  unknownEnumValue: HealthStatus.unknownDefaultOpenApi,
  )


  final HealthStatus db;



  @JsonKey(
    
    name: r'status',
    required: true,
    includeIfNull: false,
  unknownEnumValue: HealthStatus.unknownDefaultOpenApi,
  )


  final HealthStatus status;





    @override
    bool operator ==(Object other) => identical(this, other) || other is HealthResponse &&
      other.ai == ai &&
      other.db == db &&
      other.status == status;

    @override
    int get hashCode =>
        ai.hashCode +
        db.hashCode +
        status.hashCode;

  factory HealthResponse.fromJson(Map<String, dynamic> json) => _$HealthResponseFromJson(json);

  Map<String, dynamic> toJson() => _$HealthResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

