# cfrms_api.api.AuthApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**login**](AuthApi.md#login) | **POST** /api/v1/auth/login | Web login
[**loginWithZalo**](AuthApi.md#loginwithzalo) | **POST** /api/v1/auth/zalo | Zalo Mini App login
[**logout**](AuthApi.md#logout) | **POST** /api/v1/auth/logout | Web logout


# **login**
> MeResponse login(loginRequest)

Web login

Authenticates web staff accounts with username and password, enforcing IP rate limit and lockout.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAuthApi();
final LoginRequest loginRequest = ; // LoginRequest | 

try {
    final response = api.login(loginRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AuthApi->login: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **loginRequest** | [**LoginRequest**](LoginRequest.md)|  | 

### Return type

[**MeResponse**](MeResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **loginWithZalo**
> ZaloLoginResponse loginWithZalo(zaloLoginRequest)

Zalo Mini App login

Verifies a Zalo Mini App user access token against Zalo Graph /v2.0/me, provisions the RESIDENT account if absent, and issues a server-side Bearer session.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAuthApi();
final ZaloLoginRequest zaloLoginRequest = ; // ZaloLoginRequest | 

try {
    final response = api.loginWithZalo(zaloLoginRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling AuthApi->loginWithZalo: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **zaloLoginRequest** | [**ZaloLoginRequest**](ZaloLoginRequest.md)|  | 

### Return type

[**ZaloLoginResponse**](ZaloLoginResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **logout**
> logout()

Web logout

Idempotent logout: deletes the active server-side session if present and always clears the web session cookie.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getAuthApi();

try {
    api.logout();
} on DioException catch (e) {
    print('Exception when calling AuthApi->logout: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

