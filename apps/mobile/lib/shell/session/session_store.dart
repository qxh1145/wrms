/// Persists the opaque session token for mobile (AD-5; A6).
abstract class SessionStore {
  Future<String?> readToken();

  Future<void> writeToken(String token);

  Future<void> clear();
}
