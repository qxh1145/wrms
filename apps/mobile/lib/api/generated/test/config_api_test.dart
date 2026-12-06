import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for ConfigApi
void main() {
  final instance = CfrmsApi().getConfigApi();

  group(ConfigApi, () {
    // Client configuration projection
    //
    // Returns role-scoped non-secret configuration, deployment metadata, and ward boundary GeoJSON.
    //
    //Future<ConfigProjectionResponse> getConfig() async
    test('test getConfig', () async {
      // TODO
    });

  });
}
