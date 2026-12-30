//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

import 'dart:async';

// ignore: unused_import
import 'dart:convert';
import 'package:cfrms_api/src/deserialize.dart';
import 'package:dio/dio.dart';

import 'package:cfrms_api/src/model/api_error.dart';
import 'package:cfrms_api/src/model/page_result_officer_account_event_response.dart';

class OfficerAccountEventsApi {

  final Dio _dio;

  const OfficerAccountEventsApi(this._dio);

  /// List account history events (officer/leader)
  /// Returns a paginated list of ACCOUNT-scoped history events, newest first, for WARD_OFFICER and WARD_LEADER.
  ///
  /// Parameters:
  /// * [page] - 1-based page number
  /// * [pageSize] - Items per page (1-100)
  /// * [cancelToken] - A [CancelToken] that can be used to cancel the operation
  /// * [headers] - Can be used to add additional headers to the request
  /// * [extras] - Can be used to add flags to the request
  /// * [validateStatus] - A [ValidateStatus] callback that can be used to determine request success based on the HTTP status of the response
  /// * [onSendProgress] - A [ProgressCallback] that can be used to get the send progress
  /// * [onReceiveProgress] - A [ProgressCallback] that can be used to get the receive progress
  ///
  /// Returns a [Future] containing a [Response] with a [PageResultOfficerAccountEventResponse] as data
  /// Throws [DioException] if API call or serialization fails
  Future<Response<PageResultOfficerAccountEventResponse>> listOfficerAccountEvents({ 
    int? page = 1,
    int? pageSize = 20,
    CancelToken? cancelToken,
    Map<String, dynamic>? headers,
    Map<String, dynamic>? extra,
    ValidateStatus? validateStatus,
    ProgressCallback? onSendProgress,
    ProgressCallback? onReceiveProgress,
  }) async {
    final _path = r'/api/v1/officer/account-events';
    final _options = Options(
      method: r'GET',
      headers: <String, dynamic>{
        ...?headers,
      },
      extra: <String, dynamic>{
        'secure': <Map<String, String>>[],
        ...?extra,
      },
      validateStatus: validateStatus,
    );

    final _queryParameters = <String, dynamic>{
      if (page != null) r'page': page,
      if (pageSize != null) r'pageSize': pageSize,
    };

    final _response = await _dio.request<Object>(
      _path,
      options: _options,
      queryParameters: _queryParameters,
      cancelToken: cancelToken,
      onSendProgress: onSendProgress,
      onReceiveProgress: onReceiveProgress,
    );

    PageResultOfficerAccountEventResponse? _responseData;

    try {
final rawData = _response.data;
_responseData = rawData == null ? null : deserialize<PageResultOfficerAccountEventResponse, PageResultOfficerAccountEventResponse>(rawData, 'PageResultOfficerAccountEventResponse', growable: true);

    } catch (error, stackTrace) {
      throw DioException(
        requestOptions: _response.requestOptions,
        response: _response,
        type: DioExceptionType.unknown,
        error: error,
        stackTrace: stackTrace,
      );
    }

    return Response<PageResultOfficerAccountEventResponse>(
      data: _responseData,
      headers: _response.headers,
      isRedirect: _response.isRedirect,
      requestOptions: _response.requestOptions,
      redirects: _response.redirects,
      statusCode: _response.statusCode,
      statusMessage: _response.statusMessage,
      extra: _response.extra,
    );
  }

}
