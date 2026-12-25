# cfrms_api.api.AdminCatalogApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createAdminCategory**](AdminCatalogApi.md#createadmincategory) | **POST** /api/v1/admin/categories | Create category with a server-generated code
[**createAdminDomain**](AdminCatalogApi.md#createadmindomain) | **POST** /api/v1/admin/domains | Create domain
[**hideAdminCategory**](AdminCatalogApi.md#hideadmincategory) | **POST** /api/v1/admin/categories/{id}/hide | Hide category
[**hideAdminDomain**](AdminCatalogApi.md#hideadmindomain) | **POST** /api/v1/admin/domains/{id}/hide | Hide domain
[**listAdminDomains**](AdminCatalogApi.md#listadmindomains) | **GET** /api/v1/admin/domains | List domains with categories
[**unhideAdminCategory**](AdminCatalogApi.md#unhideadmincategory) | **POST** /api/v1/admin/categories/{id}/unhide | Unhide category
[**unhideAdminDomain**](AdminCatalogApi.md#unhideadmindomain) | **POST** /api/v1/admin/domains/{id}/unhide | Unhide domain
[**updateAdminCategory**](AdminCatalogApi.md#updateadmincategory) | **PATCH** /api/v1/admin/categories/{id} | Rename category
[**updateAdminDomain**](AdminCatalogApi.md#updateadmindomain) | **PATCH** /api/v1/admin/domains/{id} | Rename domain


# **createAdminCategory**
> createAdminCategory(adminCreateCategoryRequest)

Create category with a server-generated code

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final AdminCreateCategoryRequest adminCreateCategoryRequest = ; // AdminCreateCategoryRequest | 

try {
    api.createAdminCategory(adminCreateCategoryRequest);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->createAdminCategory: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **adminCreateCategoryRequest** | [**AdminCreateCategoryRequest**](AdminCreateCategoryRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **createAdminDomain**
> createAdminDomain(adminCreateDomainRequest)

Create domain

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final AdminCreateDomainRequest adminCreateDomainRequest = ; // AdminCreateDomainRequest | 

try {
    api.createAdminDomain(adminCreateDomainRequest);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->createAdminDomain: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **adminCreateDomainRequest** | [**AdminCreateDomainRequest**](AdminCreateDomainRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **hideAdminCategory**
> hideAdminCategory(id)

Hide category

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.hideAdminCategory(id);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->hideAdminCategory: $e\n');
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

# **hideAdminDomain**
> hideAdminDomain(id)

Hide domain

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.hideAdminDomain(id);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->hideAdminDomain: $e\n');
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

# **listAdminDomains**
> AdminDomainsResponse listAdminDomains()

List domains with categories

Returns all domains and categories, including hidden rows, with the pilot-domain flag.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();

try {
    final response = api.listAdminDomains();
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->listAdminDomains: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**AdminDomainsResponse**](AdminDomainsResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **unhideAdminCategory**
> unhideAdminCategory(id)

Unhide category

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.unhideAdminCategory(id);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->unhideAdminCategory: $e\n');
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

# **unhideAdminDomain**
> unhideAdminDomain(id)

Unhide domain

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    api.unhideAdminDomain(id);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->unhideAdminDomain: $e\n');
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

# **updateAdminCategory**
> updateAdminCategory(id, adminUpdateCategoryRequest)

Rename category

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final AdminUpdateCategoryRequest adminUpdateCategoryRequest = ; // AdminUpdateCategoryRequest | 

try {
    api.updateAdminCategory(id, adminUpdateCategoryRequest);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->updateAdminCategory: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **adminUpdateCategoryRequest** | [**AdminUpdateCategoryRequest**](AdminUpdateCategoryRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **updateAdminDomain**
> updateAdminDomain(id, adminUpdateDomainRequest)

Rename domain

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminCatalogApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final AdminUpdateDomainRequest adminUpdateDomainRequest = ; // AdminUpdateDomainRequest | 

try {
    api.updateAdminDomain(id, adminUpdateDomainRequest);
} on DioException catch (e) {
    print('Exception when calling AdminCatalogApi->updateAdminDomain: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **adminUpdateDomainRequest** | [**AdminUpdateDomainRequest**](AdminUpdateDomainRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

