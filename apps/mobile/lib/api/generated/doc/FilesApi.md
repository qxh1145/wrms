# cfrms_api.api.FilesApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**download**](FilesApi.md#download) | **GET** /api/v1/files/{id} | Download signed image


# **download**
> Uint8List download(id, expires, sig, reveal)

Download signed image

Streams an image when the HMAC signature and expiration are valid.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getFilesApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final int expires = 789; // int | 
final String sig = sig_example; // String | 
final int reveal = 56; // int | 

try {
    final response = api.download(id, expires, sig, reveal);
    print(response);
} on DioException catch (e) {
    print('Exception when calling FilesApi->download: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **expires** | **int**|  | 
 **sig** | **String**|  | 
 **reveal** | **int**|  | [optional] [default to 0]

### Return type

[**Uint8List**](Uint8List.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*, application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

