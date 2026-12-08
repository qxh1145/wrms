import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for ResidentCatalogApi
void main() {
  final instance = CfrmsApi().getResidentCatalogApi();

  group(ResidentCatalogApi, () {
    // List active domains and categories
    //
    // Returns active domains with their active categories and pilot flag.
    //
    //Future<ResidentCategoriesResponse> getCategories() async
    test('test getCategories', () async {
      // TODO
    });

  });
}
