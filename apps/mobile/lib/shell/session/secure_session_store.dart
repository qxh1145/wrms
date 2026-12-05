import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import 'session_store.dart';

const _kSessionTokenKey = 'cfrms_session_token';

/// Token storage backed by [FlutterSecureStorage] (Story 0.14 AC).
class SecureSessionStore implements SessionStore {
  SecureSessionStore({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  final FlutterSecureStorage _storage;

  @override
  Future<String?> readToken() => _storage.read(key: _kSessionTokenKey);

  @override
  Future<void> writeToken(String token) =>
      _storage.write(key: _kSessionTokenKey, value: token);

  @override
  Future<void> clear() => _storage.delete(key: _kSessionTokenKey);
}
