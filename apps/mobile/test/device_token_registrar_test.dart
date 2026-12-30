import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:wrms/shell/push/device_token_registrar.dart';

class _CaptureAdapter implements HttpClientAdapter {
  RequestOptions? last;

  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    last = options;
    return ResponseBody.fromString('', 204);
  }
}

void main() {
  test('HttpDeviceTokenRegistrar posts assignee device-token', () async {
    final dio = Dio(BaseOptions(baseUrl: 'http://example.test'));
    final adapter = _CaptureAdapter();
    dio.httpClientAdapter = adapter;
    final registrar = HttpDeviceTokenRegistrar(dio);

    await registrar.register('fcm-xyz');

    expect(adapter.last?.path, '/api/v1/assignee/device-token');
    expect(adapter.last?.method, 'POST');
    expect(adapter.last?.data, {'token': 'fcm-xyz'});
  });
}
