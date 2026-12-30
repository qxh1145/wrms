import 'package:test/test.dart';
import 'package:cfrms_api/cfrms_api.dart';


/// tests for AuthApi
void main() {
  final instance = CfrmsApi().getAuthApi();

  group(AuthApi, () {
    // Staff login
    //
    // Authenticates staff accounts with username and password. Web (`X-Client: web` or omitted) issues a session cookie; mobile (`X-Client: mobile`) returns the opaque Bearer token in the body. Enforces IP rate limit and lockout.
    //
    //Future<LoginResponse> login(LoginRequest loginRequest) async
    test('test login', () async {
      // TODO
    });

    // Zalo Mini App login
    //
    // Verifies a Zalo Mini App user access token against Zalo Graph /v2.0/me, provisions the RESIDENT account if absent, and issues a server-side Bearer session.
    //
    //Future<ZaloLoginResponse> loginWithZalo(ZaloLoginRequest zaloLoginRequest) async
    test('test loginWithZalo', () async {
      // TODO
    });

    // Logout
    //
    // Idempotent logout: revokes the active server-side session if present, optionally deletes this device's FCM token when still owned by the actor, and always clears the web session cookie.
    //
    //Future logout({ LogoutRequest logoutRequest }) async
    test('test logout', () async {
      // TODO
    });

  });
}
