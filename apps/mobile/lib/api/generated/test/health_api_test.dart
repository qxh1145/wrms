import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for HealthApi
void main() {
  final instance = CfrmsApi().getHealthApi();

  group(HealthApi, () {
    // Database health
    //
    // Anonymous readiness probe. HTTP 503 keeps a HealthResponse body when the database is down.
    //
    //Future<HealthResponse> health() async
    test('test health', () async {
      // TODO
    });

  });
}
