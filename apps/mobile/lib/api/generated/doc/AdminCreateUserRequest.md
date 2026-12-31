# cfrms_api.model.AdminCreateUserRequest

## Load the model package
```dart
import 'package:cfrms_api/api.dart';
```

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**fullName** | **String** | Staff display full name | 
**initialPassword** | **String** | Initial password (minimum 8 characters); user must change it on first login | 
**position** | **String** | Optional staff job title / position | [optional] 
**role** | [**Role**](Role.md) |  | 
**unitId** | **String** | Processing unit ID (required for TASK_ASSIGNEE, must be null for other roles) | [optional] 
**username** | **String** | Unique staff username (3-50 chars: letters, digits, ., _, -) | 

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


