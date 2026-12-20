# cfrms_api.api.OfficerAccountEventsApi

## Load the API package
```dart
import 'package:cfrms_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**listOfficerAccountEvents**](OfficerAccountEventsApi.md#listofficeraccountevents) | **GET** /api/v1/officer/account-events | List account history events (officer/leader)


# **listOfficerAccountEvents**
> PageResultOfficerAccountEventResponse listOfficerAccountEvents(page, pageSize)

List account history events (officer/leader)

Returns a paginated list of ACCOUNT-scoped history events, newest first, for WARD_OFFICER and WARD_LEADER.

### Example
```dart
import 'package:cfrms_api/api.dart';

final api = CfrmsApi().getOfficerAccountEventsApi();
final int page = 56; // int | 1-based page number
final int pageSize = 56; // int | Items per page (1-100)

try {
    final response = api.listOfficerAccountEvents(page, pageSize);
    print(response);
} on DioException catch (e) {
    print('Exception when calling OfficerAccountEventsApi->listOfficerAccountEvents: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **page** | **int**| 1-based page number | [optional] [default to 1]
 **pageSize** | **int**| Items per page (1-100) | [optional] [default to 20]

### Return type

[**PageResultOfficerAccountEventResponse**](PageResultOfficerAccountEventResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

