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
[**lockAdminUser**](AdminUsersApi.md#lockadminuser) | **POST** /api/v1/admin/users/{id}/lock | Lock staff account
[**resetAdminUserPassword**](AdminUsersApi.md#resetadminuserpassword) | **POST** /api/v1/admin/users/{id}/reset-password | Reset staff account password
[**unlockAdminUser**](AdminUsersApi.md#unlockadminuser) | **POST** /api/v1/admin/users/{id}/unlock | Unlock staff account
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

# **lockAdminUser**
> AdminUserResponse lockAdminUser(id)

Lock staff account

Locks a staff account, revokes all active sessions and push device tokens, and records an ACCOUNT_LOCKED history event.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    final response = api.lockAdminUser(id);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->lockAdminUser: $e\n');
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

# **resetAdminUserPassword**
> AdminUserResponse resetAdminUserPassword(id, adminResetPasswordRequest)

Reset staff account password

Stores a new Argon2id password hash, forces password change on next login, clears failed login attempts and temporary lockout, revokes all active sessions, and records an ACCOUNT_PASSWORD_RESET history event.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 
final AdminResetPasswordRequest adminResetPasswordRequest = ; // AdminResetPasswordRequest | 

try {
    final response = api.resetAdminUserPassword(id, adminResetPasswordRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->resetAdminUserPassword: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 
 **adminResetPasswordRequest** | [**AdminResetPasswordRequest**](AdminResetPasswordRequest.md)|  | 

### Return type

[**AdminUserResponse**](AdminUserResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **unlockAdminUser**
> AdminUserResponse unlockAdminUser(id)

Unlock staff account

Clears lockedAt on a locked staff account so it can sign in again with its existing password, and records an ACCOUNT_UNLOCKED history event.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAdminUsersApi();
final String id = 38400000-8cf0-11bd-b23e-10b96e4ef00d; // String | 

try {
    final response = api.unlockAdminUser(id);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AdminUsersApi->unlockAdminUser: $e\n');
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

# **updateAdminUser**
> AdminUserResponse updateAdminUser(id, adminUpdateUserRequest)

Update staff account

Updates a staff account's fullName, position, and (for TASK_ASSIGNEE) unitId. Username, role, and self-service profile fields cannot be edited.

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

