import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import 'session_store.dart';

const _kSessionTokenKey = 'cfrms_session_token';

/// Token storage backed by [FlutterSecureStorage] (Story 0.14 AC).
class SecureSessionStore extends SessionStore {
  SecureSessionStore({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  final FlutterSecureStorage _storage;

  @override
  Future<String?> readToken() => _storage.read(key: _kSessionTokenKey);

  @override
  Future<void> writeToken(String token) async {
    await _storage.write(key: _kSessionTokenKey, value: token);
    notifyListeners();
  }

  @override
  Future<void> clear() async {
    await _storage.delete(key: _kSessionTokenKey);
    notifyListeners();
  }
}
