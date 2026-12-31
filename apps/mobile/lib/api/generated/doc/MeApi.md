# cfrms_api.api.MeApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**changePassword**](MeApi.md#changepassword) | **POST** /api/v1/me/password | Change password
[**deleteMyAvatar**](MeApi.md#deletemyavatar) | **DELETE** /api/v1/me/avatar | Remove current account avatar
[**getMe**](MeApi.md#getme) | **GET** /api/v1/me | Get current account
[**updateMe**](MeApi.md#updateme) | **PATCH** /api/v1/me | Update current account profile
[**uploadMyAvatar**](MeApi.md#uploadmyavatar) | **POST** /api/v1/me/avatar | Upload current account avatar


# **changePassword**
> changePassword(changePasswordRequest)

Change password

Validates current password (counting wrong current passwords against the lockout counter), updates Argon2id hash, clears must_change_password, revokes other sessions, and rotates the current web session cookie.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getMeApi();
final ChangePasswordRequest changePasswordRequest = ; // ChangePasswordRequest | 

try {
    api.changePassword(changePasswordRequest);
} on DioException catch (e) {
    print('Exception when calling MeApi->changePassword: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **changePasswordRequest** | [**ChangePasswordRequest**](ChangePasswordRequest.md)|  | 

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **deleteMyAvatar**
> MeResponse deleteMyAvatar()

Remove current account avatar

Detaches the current avatar for staff roles so the unattached image can expire and be cleaned up.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getMeApi();

try {
    final response = api.deleteMyAvatar();
    print(response);
} on DioException catch (e) {
    print('Exception when calling MeApi->deleteMyAvatar: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**MeResponse**](MeResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **getMe**
> MeResponse getMe()

Get current account

Returns identity, role, and forced password-change flag for the active session.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getMeApi();

try {
    final response = api.getMe();
    print(response);
} on DioException catch (e) {
    print('Exception when calling MeApi->getMe: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**MeResponse**](MeResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **updateMe**
> MeResponse updateMe(updateMeRequest)

Update current account profile

Updates editable profile fields for the active session. Staff may update fullName, yearOfBirth, phone, and email; RESIDENT may only update fullName.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getMeApi();
final UpdateMeRequest updateMeRequest = ; // UpdateMeRequest | 

try {
    final response = api.updateMe(updateMeRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling MeApi->updateMe: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **updateMeRequest** | [**UpdateMeRequest**](UpdateMeRequest.md)|  | 

### Return type

[**MeResponse**](MeResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **uploadMyAvatar**
> MeResponse uploadMyAvatar(file)

Upload current account avatar

Validates, strips metadata, stores, and attaches an avatar image for staff roles.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getMeApi();
final MultipartFile file = BINARY_DATA_HERE; // MultipartFile | 

try {
    final response = api.uploadMyAvatar(file);
    print(response);
} on DioException catch (e) {
    print('Exception when calling MeApi->uploadMyAvatar: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **file** | **MultipartFile**|  | 

### Return type

[**MeResponse**](MeResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

