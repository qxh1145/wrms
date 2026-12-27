# cfrms_api.model.OfficerAccountEventResponse

## Load the model package
```dart
import 'package:cfrms_api/api.dart';
```

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**actorFullName** | **String** | Actor full name when available | [optional] 
**actorType** | [**HistoryActorType**](HistoryActorType.md) |  | 
**actorUserId** | **String** | Actor account ID when actorType is USER | [optional] 
**actorUsername** | **String** | Actor username when available | [optional] 
**eventType** | [**HistoryEventType**](HistoryEventType.md) |  | 
**id** | **String** | History event ID | 
**occurredAt** | [**DateTime**](DateTime.md) | Event timestamp in UTC (ISO-8601) | 
**targetFullName** | **String** | Target full name when available | [optional] 
**targetUserId** | **String** | Target account ID | [optional] 
**targetUsername** | **String** | Target username when available | [optional] 

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


