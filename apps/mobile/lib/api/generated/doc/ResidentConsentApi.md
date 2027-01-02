# cfrms_api.api.ResidentConsentApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**acceptResidentConsent**](ResidentConsentApi.md#acceptresidentconsent) | **POST** /api/v1/resident/consent | Accept the active consent version
[**getResidentConsent**](ResidentConsentApi.md#getresidentconsent) | **GET** /api/v1/resident/consent | Get active consent content and acceptance state


# **acceptResidentConsent**
> ResidentConsentResponse acceptResidentConsent(residentConsentRequest)

Accept the active consent version

Idempotently records the authenticated resident's acceptance of the active consent version; rejects outdated versions with 409 CONSENT_VERSION_OUTDATED.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getResidentConsentApi();
final ResidentConsentRequest residentConsentRequest = ; // ResidentConsentRequest | 

try {
    final response = api.acceptResidentConsent(residentConsentRequest);
    print(response);
} on DioException catch (e) {
    print('Exception when calling ResidentConsentApi->acceptResidentConsent: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **residentConsentRequest** | [**ResidentConsentRequest**](ResidentConsentRequest.md)|  | 

### Return type

[**ResidentConsentResponse**](ResidentConsentResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **getResidentConsent**
> ResidentConsentResponse getResidentConsent()

Get active consent content and acceptance state

Returns the current consent version, content, and whether the authenticated resident has accepted that version.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getResidentConsentApi();

try {
    final response = api.getResidentConsent();
    print(response);
} on DioException catch (e) {
    print('Exception when calling ResidentConsentApi->getResidentConsent: $e\n');
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ResidentConsentResponse**](ResidentConsentResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

