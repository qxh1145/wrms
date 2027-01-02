# cfrms_api.model.ResidentConsentResponse

## Load the model package
```dart
import 'package:cfrms_api/api.dart';
```

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**consented** | **bool** | Whether the authenticated resident has accepted the active version | 
**consentedAt** | [**DateTime**](DateTime.md) | UTC timestamp when the resident accepted the active version, or null if not yet accepted | [optional] 
**content** | **String** | Active consent content configured in system settings | 
**version** | **int** | Active consent text version | 

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


