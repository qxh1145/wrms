# cfrms_api.api.AdminUsersApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createAdminUser**](AdminUsersApi.md#createadminuser) | **POST** /api/v1/admin/users | Create staff account
[**getAdminUser**](AdminUsersApi.md#getadminuser) | **GET** /api/v1/admin/users/{id} | Get staff account details
[**listAdminUsers**](AdminUsersApi.md#listadminusers) | **GET** /api/v1/admin/users | List staff accounts
[**updateAdminUser**](AdminUsersApi.md#updateadminuser) | **PATCH** /api/v1/admin/users/{id} | Update staff account


# **createAdminUser**
> AdminUserResponse createAdminUser(adminCreateUserRequest)

Create staff account

Creates a WARD_OFFICER, WARD_LEADER, TASK_ASSIGNEE, or ADMIN account with an initial password requiring change on first login.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final AdminCreateUserRequest adminCreateUserRequest = ; // AdminCreateUserRequest | 

try {
    final response = api.createAdminUser(adminCreateUserRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->createAdminUser: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **adminCreateUserRequest** | [**AdminCreateUserRequest**](AdminCreateUserRequest.md)|  | 

### Return type

[**AdminUserResponse**](AdminUserResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **getAdminUser**
> AdminUserResponse getAdminUser(id)

Get staff account details

Returns details for a non-resident user by id, or 404 when not found or RESIDENT.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    final response = api.getAdminUser(id);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->getAdminUser: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 

### Return type

[**AdminUserResponse**](AdminUserResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **listAdminUsers**
> PageResultAdminUserResponse listAdminUsers(role, unitId, locked, page, pageSize)

List staff accounts

Returns a paginated list of staff accounts excluding RESIDENT users, filterable by role, unitId, and locked status.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String role = role_example; // String | Optional role filter
final String unitId = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | Optional processing unit filter
final bool locked = true; // bool | Optional lock status filter
final int page = 56; // int | 1-based page number
final int pageSize = 56; // int | Items per page (1-100)

try {
    final response = api.listAdminUsers(role, unitId, locked, page, pageSize);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->listAdminUsers: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **role** | **String**| Optional role filter | [optional] 
 **unitId** | **String**| Optional processing unit filter | [optional] 
 **locked** | **bool**| Optional lock status filter | [optional] 
 **page** | **int**| 1-based page number | [optional] [default to 1]
 **pageSize** | **int**| Items per page (1-100) | [optional] [default to 20]

### Return type

[**PageResultAdminUserResponse**](PageResultAdminUserResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **updateAdminUser**
> AdminUserResponse updateAdminUser(id, adminUpdateUserRequest)

Update staff account

Updates a staff account's fullName and (for TASK_ASSIGNEE) unitId. Username and role cannot be edited.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final AdminUpdateUserRequest adminUpdateUserRequest = ; // AdminUpdateUserRequest | 

try {
    final response = api.updateAdminUser(id, adminUpdateUserRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->updateAdminUser: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **adminUpdateUserRequest** | [**AdminUpdateUserRequest**](AdminUpdateUserRequest.md)|  | 

### Return type

[**AdminUserResponse**](AdminUserResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

