import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for UploadsApi
void main() {
  final instance = CfrmsApi().getUploadsApi();

  group(UploadsApi, () {
    // Upload an image
    //
    // Validates, re-encodes without metadata, and stores a single image.
    //
    //Future<UploadResponse> upload(MultipartFile file, { String source_, String capturedAt, double lat, double lng, String idempotencyKey }) async
    test('test upload', () async {
      // TODO
    });

  });
}
