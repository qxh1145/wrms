# cfrms_api.api.HealthApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**health**](HealthApi.md#health) | **GET** /api/v1/health | Database health


# **health**
> HealthResponse health()

Database health

Anonymous readiness probe. HTTP 503 keeps a HealthResponse body when the database is down.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getHealthApi();

try {
    final response = api.health();
    print(response);
} on DioException catch (e) {
    print('Exception when calling HealthApi->health: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**HealthResponse**](HealthResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

