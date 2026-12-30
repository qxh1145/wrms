import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AdminCatalogApi
void main() {
  final instance = CfrmsApi().getAdminCatalogApi();

  group(AdminCatalogApi, () {
    // Create category with a server-generated code
    //
    //Future createAdminCategory(AdminCreateCategoryRequest adminCreateCategoryRequest) async
    test('test createAdminCategory', () async {
      // TODO
    });

    // Create domain
    //
    //Future createAdminDomain(AdminCreateDomainRequest adminCreateDomainRequest) async
    test('test createAdminDomain', () async {
      // TODO
    });

    // Hide category
    //
    //Future hideAdminCategory(String id) async
    test('test hideAdminCategory', () async {
      // TODO
    });

    // Hide domain
    //
    //Future hideAdminDomain(String id) async
    test('test hideAdminDomain', () async {
      // TODO
    });

    // List domains with categories
    //
    // Returns all domains and categories, including hidden rows, with the pilot-domain flag.
    //
    //Future<AdminDomainsResponse> listAdminDomains() async
    test('test listAdminDomains', () async {
      // TODO
    });

    // Unhide category
    //
    //Future unhideAdminCategory(String id) async
    test('test unhideAdminCategory', () async {
      // TODO
    });

    // Unhide domain
    //
    //Future unhideAdminDomain(String id) async
    test('test unhideAdminDomain', () async {
      // TODO
    });

    // Rename category
    //
    //Future updateAdminCategory(String id, AdminUpdateCategoryRequest adminUpdateCategoryRequest) async
    test('test updateAdminCategory', () async {
      // TODO
    });

    // Rename domain
    //
    //Future updateAdminDomain(String id, AdminUpdateDomainRequest adminUpdateDomainRequest) async
    test('test updateAdminDomain', () async {
      // TODO
    });

  });
}
