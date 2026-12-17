# cfrms_api.api.AdminUnitsApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createAdminUnit**](AdminUnitsApi.md#createadminunit) | **POST** /api/v1/admin/units | Create processing unit
[**getAdminUnit**](AdminUnitsApi.md#getadminunit) | **GET** /api/v1/admin/units/{id} | Get processing unit and assigned staff
[**hideAdminUnit**](AdminUnitsApi.md#hideadminunit) | **POST** /api/v1/admin/units/{id}/hide | Hide processing unit
[**listAdminUnitAssignmentOptions**](AdminUnitsApi.md#listadminunitassignmentoptions) | **GET** /api/v1/admin/units/assignment-options | List assignable processing units
[**listAdminUnits**](AdminUnitsApi.md#listadminunits) | **GET** /api/v1/admin/units | List processing units
[**unhideAdminUnit**](AdminUnitsApi.md#unhideadminunit) | **POST** /api/v1/admin/units/{id}/unhide | Unhide processing unit
[**updateAdminUnit**](AdminUnitsApi.md#updateadminunit) | **PATCH** /api/v1/admin/units/{id} | Update processing unit


# **createAdminUnit**
> createAdminUnit(adminCreateUnitRequest)

Create processing unit

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();
final AdminCreateUnitRequest adminCreateUnitRequest = ; // AdminCreateUnitRequest | 

try {
    api.createAdminUnit(adminCreateUnitRequest);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->createAdminUnit: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **adminCreateUnitRequest** | [**AdminCreateUnitRequest**](AdminCreateUnitRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **getAdminUnit**
> AdminUnitDetailsResponse getAdminUnit(id)

Get processing unit and assigned staff

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    final response = api.getAdminUnit(id);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->getAdminUnit: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 

### Return type

[**AdminUnitDetailsResponse**](AdminUnitDetailsResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **hideAdminUnit**
> hideAdminUnit(id)

Hide processing unit

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.hideAdminUnit(id);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->hideAdminUnit: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **listAdminUnitAssignmentOptions**
> AdminUnitsResponse listAdminUnitAssignmentOptions()

List assignable processing units

Returns visible IN_SYSTEM units for TASK_ASSIGNEE account creation and editing.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();

try {
    final response = api.listAdminUnitAssignmentOptions();
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->listAdminUnitAssignmentOptions: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**AdminUnitsResponse**](AdminUnitsResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **listAdminUnits**
> AdminUnitsManagementResponse listAdminUnits()

List processing units

Returns all processing units, including hidden units, with account counts.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();

try {
    final response = api.listAdminUnits();
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->listAdminUnits: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**AdminUnitsManagementResponse**](AdminUnitsManagementResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **unhideAdminUnit**
> unhideAdminUnit(id)

Unhide processing unit

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.unhideAdminUnit(id);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->unhideAdminUnit: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **updateAdminUnit**
> updateAdminUnit(id, adminUpdateUnitRequest)

Update processing unit

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUnitsApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final AdminUpdateUnitRequest adminUpdateUnitRequest = ; // AdminUpdateUnitRequest | 

try {
    api.updateAdminUnit(id, adminUpdateUnitRequest);
} on DioException catch (e) {
    print('Exception when calling AdminUnitsApi->updateAdminUnit: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **adminUpdateUnitRequest** | [**AdminUpdateUnitRequest**](AdminUpdateUnitRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

