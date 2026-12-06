# cfrms_api.api.ConfigApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getConfig**](ConfigApi.md#getconfig) | **GET** /api/v1/config | Client configuration projection


# **getConfig**
> ConfigProjectionResponse getConfig()

Client configuration projection

Returns role-scoped non-secret configuration, deployment metadata, and ward boundary GeoJSON.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getConfigApi();

try {
    final response = api.getConfig();
    print(response);
} on DioException catch (e) {
    print('Exception when calling ConfigApi->getConfig: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ConfigProjectionResponse**](ConfigProjectionResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

