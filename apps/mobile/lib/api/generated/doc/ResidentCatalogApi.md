# cfrms_api.api.ResidentCatalogApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getCategories**](ResidentCatalogApi.md#getcategories) | **GET** /api/v1/resident/categories | List active domains and categories


# **getCategories**
> ResidentCategoriesResponse getCategories()

List active domains and categories

Returns active domains with their active categories and pilot flag.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getResidentCatalogApi();

try {
    final response = api.getCategories();
    print(response);
} on DioException catch (e) {
    print('Exception when calling ResidentCatalogApi->getCategories: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ResidentCategoriesResponse**](ResidentCategoriesResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

