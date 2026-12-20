//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/history_actor_type.dart';
import 'package:cfrms_api/src/model/history_event_type.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'officer_account_event_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class OfficerAccountEventResponse {
  /// Returns a new [OfficerAccountEventResponse] instance.
  OfficerAccountEventResponse({

     this.actorFullName,

    required  this.actorType,

     this.actorUserId,

     this.actorUsername,

    required  this.eventType,

    required  this.id,

    required  this.occurredAt,

     this.targetFullName,

     this.targetUserId,

     this.targetUsername,
  });

      /// Actor full name when available
  @JsonKey(
    
    name: r'actorFullName',
    required: false,
    includeIfNull: false,
  )


  final String? actorFullName;



  @JsonKey(
    
    name: r'actorType',
    required: true,
    includeIfNull: false,
  unknownEnumValue: HistoryActorType.unknownDefaultOpenApi,
  )


  final HistoryActorType actorType;



      /// Actor account ID when actorType is USER
  @JsonKey(
    
    name: r'actorUserId',
    required: false,
    includeIfNull: false,
  )


  final String? actorUserId;



      /// Actor username when available
  @JsonKey(
    
    name: r'actorUsername',
    required: false,
    includeIfNull: false,
  )


  final String? actorUsername;



  @JsonKey(
    
    name: r'eventType',
    required: true,
    includeIfNull: false,
  unknownEnumValue: HistoryEventType.unknownDefaultOpenApi,
  )


  final HistoryEventType eventType;



      /// History event ID
  @JsonKey(
    
    name: r'id',
    required: true,
    includeIfNull: false,
  )


  final String id;



      /// Event timestamp in UTC (ISO-8601)
  @JsonKey(
    
    name: r'occurredAt',
    required: true,
    includeIfNull: false,
  )


  final DateTime occurredAt;



      /// Target full name when available
  @JsonKey(
    
    name: r'targetFullName',
    required: false,
    includeIfNull: false,
  )


  final String? targetFullName;



      /// Target account ID
  @JsonKey(
    
    name: r'targetUserId',
    required: false,
    includeIfNull: false,
  )


  final String? targetUserId;



      /// Target username when available
  @JsonKey(
    
    name: r'targetUsername',
    required: false,
    includeIfNull: false,
  )


  final String? targetUsername;





    @override
    bool operator ==(Object other) => identical(this, other) || other is OfficerAccountEventResponse &&
      other.actorFullName == actorFullName &&
      other.actorType == actorType &&
      other.actorUserId == actorUserId &&
      other.actorUsername == actorUsername &&
      other.eventType == eventType &&
      other.id == id &&
      other.occurredAt == occurredAt &&
      other.targetFullName == targetFullName &&
      other.targetUserId == targetUserId &&
      other.targetUsername == targetUsername;

    @override
    int get hashCode =>
        (actorFullName == null ? 0 : actorFullName.hashCode) +
        actorType.hashCode +
        (actorUserId == null ? 0 : actorUserId.hashCode) +
        (actorUsername == null ? 0 : actorUsername.hashCode) +
        eventType.hashCode +
        id.hashCode +
        occurredAt.hashCode +
        (targetFullName == null ? 0 : targetFullName.hashCode) +
        (targetUserId == null ? 0 : targetUserId.hashCode) +
        (targetUsername == null ? 0 : targetUsername.hashCode);

  factory OfficerAccountEventResponse.fromJson(Map<String, dynamic> json) => _$OfficerAccountEventResponseFromJson(json);

  Map<String, dynamic> toJson() => _$OfficerAccountEventResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

