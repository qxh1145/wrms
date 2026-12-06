# cfrms_api.api.UploadsApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**upload**](UploadsApi.md#upload) | **POST** /api/v1/uploads | Upload an image


# **upload**
> UploadResponse upload(file, source_, capturedAt, lat, lng)

Upload an image

Validates, re-encodes without metadata, and stores a single image.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getUploadsApi();
final MultipartFile file = BINARY_DATA_HERE; // MultipartFile | 
final String source_ = source__example; // String | 
final String capturedAt = capturedAt_example; // String | 
final double lat = 1.2; // double | 
final double lng = 1.2; // double | 

try {
    final response = api.upload(file, source_, capturedAt, lat, lng);
    print(response);
} on DioException catch (e) {
    print('Exception when calling UploadsApi->upload: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **file** | **MultipartFile**|  | 
 **source_** | **String**|  | [optional] 
 **capturedAt** | **String**|  | [optional] 
 **lat** | **double**|  | [optional] 
 **lng** | **double**|  | [optional] 

### Return type

[**UploadResponse**](UploadResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

