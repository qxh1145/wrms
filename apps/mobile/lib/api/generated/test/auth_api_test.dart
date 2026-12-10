import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AuthApi
void main() {
  final instance = CfrmsApi().getAuthApi();

  group(AuthApi, () {
    // Web login
    //
    // Authenticates web staff accounts with username and password, enforcing IP rate limit and lockout.
    //
    //Future<MeResponse> login(LoginRequest loginRequest) async
    test('test login', () async {
      // TODO
    });

    // Web logout
    //
    // Deletes the active server-side session and clears the session cookie.
    //
    //Future logout() async
    test('test logout', () async {
      // TODO
    });

  });
}
