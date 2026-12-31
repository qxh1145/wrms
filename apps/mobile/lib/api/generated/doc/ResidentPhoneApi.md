# cfrms_api.api.ResidentPhoneApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**registerResidentPhone**](ResidentPhoneApi.md#registerresidentphone) | **POST** /api/v1/resident/phone | Register resident phone


# **registerResidentPhone**
> ResidentPhoneResponse registerResidentPhone(residentPhoneRequest)

Register resident phone

Completes first-time resident registration with a Zalo phone token. Does not overwrite an existing registration.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getResidentPhoneApi();
final ResidentPhoneRequest residentPhoneRequest = ; // ResidentPhoneRequest | 

try {
    final response = api.registerResidentPhone(residentPhoneRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling ResidentPhoneApi->registerResidentPhone: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **residentPhoneRequest** | [**ResidentPhoneRequest**](ResidentPhoneRequest.md)|  | 

### Return type

[**ResidentPhoneResponse**](ResidentPhoneResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

