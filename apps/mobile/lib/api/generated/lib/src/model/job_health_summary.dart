//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/job_run_status.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'job_health_summary.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class JobHealthSummary {
  /// Returns a new [JobHealthSummary] instance.
  JobHealthSummary({

    required  this.finishedAt,

    required  this.jobName,

    required  this.processedCount,

    required  this.startedAt,

    required  this.status,
  });

  @JsonKey(
    
    name: r'finishedAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime finishedAt;



  @JsonKey(
    
    name: r'jobName',
    required: true,
    includeIfNull: false,
  )


  final String jobName;



  @JsonKey(
    
    name: r'processedCount',
    required: true,
    includeIfNull: false,
  )


  final int processedCount;



  @JsonKey(
    
    name: r'startedAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime startedAt;



  @JsonKey(
    
    name: r'status',
    required: true,
    includeIfNull: false,
  unknownEnumValue: JobRunStatus.unknownDefaultOpenApi,
  )


  final JobRunStatus status;





    @override
    bool operator ==(Object other) => identical(this, other) || other is JobHealthSummary &&
      other.finishedAt == finishedAt &&
      other.jobName == jobName &&
      other.processedCount == processedCount &&
      other.startedAt == startedAt &&
      other.status == status;

    @override
    int get hashCode =>
        finishedAt.hashCode +
        jobName.hashCode +
        processedCount.hashCode +
        startedAt.hashCode +
        status.hashCode;

  factory JobHealthSummary.fromJson(Map<String, dynamic> json) => _$JobHealthSummaryFromJson(json);

  Map<String, dynamic> toJson() => _$JobHealthSummaryToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

