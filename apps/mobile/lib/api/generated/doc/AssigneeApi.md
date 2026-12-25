# cfrms_api.api.AssigneeApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**registerDeviceToken**](AssigneeApi.md#registerdevicetoken) | **POST** /api/v1/assignee/device-token | Register FCM device token


# **registerDeviceToken**
> registerDeviceToken(deviceTokenRequest)

Register FCM device token

Registers the device FCM token for the authenticated TASK_ASSIGNEE. If the token already exists for another account, it is reassigned to this account.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAssigneeApi();
final DeviceTokenRequest deviceTokenRequest = ; // DeviceTokenRequest | 

try {
    api.registerDeviceToken(deviceTokenRequest);
} on DioException catch (e) {
    print('Exception when calling AssigneeApi->registerDeviceToken: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **deviceTokenRequest** | [**DeviceTokenRequest**](DeviceTokenRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

