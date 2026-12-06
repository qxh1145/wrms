import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for FilesApi
void main() {
  final instance = CfrmsApi().getFilesApi();

  group(FilesApi, () {
    // Download signed image
    //
    // Streams an image when the HMAC signature and expiration are valid.
    //
    //Future<Uint8List> download(String id, int expires, String sig, { int reveal }) async
    test('test download', () async {
      // TODO
    });

  });
}
