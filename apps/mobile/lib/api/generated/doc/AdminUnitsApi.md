# cfrms_api.api.AdminUnitsApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**listAdminUnits**](AdminUnitsApi.md#listadminunits) | **GET** /api/v1/admin/units | List active in-system units


# **listAdminUnits**
> AdminUnitsResponse listAdminUnits()

List active in-system units

Returns visible IN_SYSTEM processing units ordered by name for TASK_ASSIGNEE assignment.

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

[**AdminUnitsResponse**](AdminUnitsResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

