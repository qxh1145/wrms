//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/boundary_feature_collection.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'config_projection_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ConfigProjectionResponse {
  /// Returns a new [ConfigProjectionResponse] instance.
  ConfigProjectionResponse({

    required  this.boundary,

    required  this.commit,

     this.compensatoryWorkdays,

     this.defaultProcessingWorkingDays,

     this.duplicateRadiusMeters,

     this.holidays,

    required  this.maxPhotosPerReport,

    required  this.maxUploadSizeMb,

     this.minMobileAppVersion,

     this.miniAppMapsApiKey,

     this.nightWindowEnd,

     this.nightWindowStart,

     this.retentionYears,

    required  this.role,

    required  this.sourceUrl,

    required  this.timezone,
  });

  @JsonKey(
    
    name: r'boundary',
    required: true,
    includeIfNull: false,
  )


  final BoundaryFeatureCollection boundary;



  @JsonKey(
    
    name: r'commit',
    required: true,
    includeIfNull: false,
  )


  final String commit;



  @JsonKey(
    
    name: r'compensatoryWorkdays',
    required: false,
    includeIfNull: false,
  )


  final List<DateTime?>? compensatoryWorkdays;



  @JsonKey(
    
    name: r'defaultProcessingWorkingDays',
    required: false,
    includeIfNull: false,
  )


  final int? defaultProcessingWorkingDays;



  @JsonKey(
    
    name: r'duplicateRadiusMeters',
    required: false,
    includeIfNull: false,
  )


  final int? duplicateRadiusMeters;



  @JsonKey(
    
    name: r'holidays',
    required: false,
    includeIfNull: false,
  )


  final List<DateTime?>? holidays;



  @JsonKey(
    
    name: r'maxPhotosPerReport',
    required: true,
    includeIfNull: false,
  )


  final int maxPhotosPerReport;



  @JsonKey(
    
    name: r'maxUploadSizeMb',
    required: true,
    includeIfNull: false,
  )


  final int maxUploadSizeMb;



  @JsonKey(
    
    name: r'minMobileAppVersion',
    required: false,
    includeIfNull: false,
  )


  final String? minMobileAppVersion;



      /// Mini App Maps JavaScript API browser key; RESIDENT only
  @JsonKey(
    
    name: r'miniAppMapsApiKey',
    required: false,
    includeIfNull: false,
  )


  final String? miniAppMapsApiKey;



  @JsonKey(
    
    name: r'nightWindowEnd',
    required: false,
    includeIfNull: false,
  )


  final String? nightWindowEnd;



  @JsonKey(
    
    name: r'nightWindowStart',
    required: false,
    includeIfNull: false,
  )


  final String? nightWindowStart;



  @JsonKey(
    
    name: r'retentionYears',
    required: false,
    includeIfNull: false,
  )


  final int? retentionYears;



  @JsonKey(
    
    name: r'role',
    required: true,
    includeIfNull: false,
  )


  final String role;



  @JsonKey(
    
    name: r'sourceUrl',
    required: true,
    includeIfNull: false,
  )


  final String sourceUrl;



  @JsonKey(
    
    name: r'timezone',
    required: true,
    includeIfNull: false,
  )


  final String timezone;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ConfigProjectionResponse &&
      other.boundary == boundary &&
      other.commit == commit &&
      other.compensatoryWorkdays == compensatoryWorkdays &&
      other.defaultProcessingWorkingDays == defaultProcessingWorkingDays &&
      other.duplicateRadiusMeters == duplicateRadiusMeters &&
      other.holidays == holidays &&
      other.maxPhotosPerReport == maxPhotosPerReport &&
      other.maxUploadSizeMb == maxUploadSizeMb &&
      other.minMobileAppVersion == minMobileAppVersion &&
      other.miniAppMapsApiKey == miniAppMapsApiKey &&
      other.nightWindowEnd == nightWindowEnd &&
      other.nightWindowStart == nightWindowStart &&
      other.retentionYears == retentionYears &&
      other.role == role &&
      other.sourceUrl == sourceUrl &&
      other.timezone == timezone;

    @override
    int get hashCode =>
        boundary.hashCode +
        commit.hashCode +
        (compensatoryWorkdays == null ? 0 : compensatoryWorkdays.hashCode) +
        (defaultProcessingWorkingDays == null ? 0 : defaultProcessingWorkingDays.hashCode) +
        (duplicateRadiusMeters == null ? 0 : duplicateRadiusMeters.hashCode) +
        (holidays == null ? 0 : holidays.hashCode) +
        maxPhotosPerReport.hashCode +
        maxUploadSizeMb.hashCode +
        (minMobileAppVersion == null ? 0 : minMobileAppVersion.hashCode) +
        (miniAppMapsApiKey == null ? 0 : miniAppMapsApiKey.hashCode) +
        (nightWindowEnd == null ? 0 : nightWindowEnd.hashCode) +
        (nightWindowStart == null ? 0 : nightWindowStart.hashCode) +
        (retentionYears == null ? 0 : retentionYears.hashCode) +
        role.hashCode +
        sourceUrl.hashCode +
        timezone.hashCode;

  factory ConfigProjectionResponse.fromJson(Map<String, dynamic> json) => _$ConfigProjectionResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ConfigProjectionResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

