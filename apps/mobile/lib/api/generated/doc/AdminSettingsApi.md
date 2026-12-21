# cfrms_api.api.AdminSettingsApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**listAdminSettings**](AdminSettingsApi.md#listadminsettings) | **GET** /api/v1/admin/settings | List system settings
[**updateAdminSetting**](AdminSettingsApi.md#updateadminsetting) | **PATCH** /api/v1/admin/settings/{key} | Update system setting


# **listAdminSettings**
> AdminSettingsResponse listAdminSettings()

List system settings

Returns all non-secret system settings with their value types and last update timestamps.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminSettingsApi();

try {
    final response = api.listAdminSettings();
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminSettingsApi->listAdminSettings: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**AdminSettingsResponse**](AdminSettingsResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **updateAdminSetting**
> AdminSettingItemResponse updateAdminSetting(key, adminUpdateSettingRequest)

Update system setting

Updates a single non-secret setting, records a CONFIG history event, and increments consent_version when consent_text changes.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminSettingsApi();
final String key = key_example; // String | 
final AdminUpdateSettingRequest adminUpdateSettingRequest = ; // AdminUpdateSettingRequest | 

try {
    final response = api.updateAdminSetting(key, adminUpdateSettingRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminSettingsApi->updateAdminSetting: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **key** | **String**|  | 
 **adminUpdateSettingRequest** | [**AdminUpdateSettingRequest**](AdminUpdateSettingRequest.md)|  | 

### Return type

[**AdminSettingItemResponse**](AdminSettingItemResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

